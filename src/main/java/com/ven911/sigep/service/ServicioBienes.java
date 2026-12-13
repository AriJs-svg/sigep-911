package com.ven911.sigep.service;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.CategoriaRepositorio;
import com.ven911.sigep.repository.FiltroBien;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.repository.PersonaRepositorio;
import com.ven911.sigep.repository.UbicacionRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.time.LocalDate;
import java.util.List;

public final class ServicioBienes extends ServicioBase {

    private final BienRepositorio bienes;
    private final CategoriaRepositorio categorias;
    private final UbicacionRepositorio ubicaciones;
    private final PersonaRepositorio personas;
    private final MovimientoRepositorio movimientos;
    private final BaseDatos baseDatos;
    private final ServicioConfiguracion configuracion;

    public ServicioBienes(BienRepositorio bienes, CategoriaRepositorio categorias, UbicacionRepositorio ubicaciones,
                          PersonaRepositorio personas, MovimientoRepositorio movimientos, BaseDatos baseDatos,
                          ServicioConfiguracion configuracion, ServicioAuditoria auditoria) {
        super(auditoria);
        this.bienes = bienes;
        this.categorias = categorias;
        this.ubicaciones = ubicaciones;
        this.personas = personas;
        this.movimientos = movimientos;
        this.baseDatos = baseDatos;
        this.configuracion = configuracion;
    }

    public List<Bien> buscar(FiltroBien filtro) {
        exigir(Permiso.BIENES_VER);
        return bienes.buscar(filtro);
    }

    public Bien buscar(int id) {
        exigir(Permiso.BIENES_VER);
        return bienes.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el bien indicado"));
    }

    public List<Bien> recientes(int limite) {
        exigir(Permiso.BIENES_VER);
        return bienes.recientes(limite);
    }

    public List<BienRepositorio.CambioCodigo> historialCodigos(int bienId) {
        exigir(Permiso.BIENES_VER);
        return bienes.historialCodigos(bienId);
    }

    public String sugerirCodigo() {
        exigir(Permiso.BIENES_CREAR);
        String general = configuracion.valor("patrimonio.prefijo", "911");
        general = (general + "000").substring(0, 3);
        for (int secuencia = 1; secuencia <= 9_999; secuencia++) {
            String candidato = general + "00" + String.format("%04d", secuencia);
            if (!bienes.codigoUsado(candidato)) {
                return candidato;
            }
        }
        throw new ValidacionException("No quedan codigos disponibles para la categoria general " + general);
    }

    public int guardar(Bien bien, String motivoCambioCodigo) {
        boolean nuevo = bien.id() == 0;
        exigir(nuevo ? Permiso.BIENES_CREAR : Permiso.BIENES_EDITAR);
        Bien validado = validar(bien, nuevo);
        String login = usuarioActual().usuario();
        int usuarioId = usuarioActual().id();

        if (!nuevo) {
            Bien anterior = buscar(validado.id());
            if (anterior.estado() == EstadoBien.DESINCORPORADO) {
                throw new ValidacionException("Un bien desincorporado no puede modificarse");
            }
            if (validado.estado() == EstadoBien.DESINCORPORADO) {
                throw new ValidacionException(
                        "El estado Desincorporado solo se alcanza mediante un expediente de desincorporacion");
            }
            boolean cambioCodigo = !anterior.codigoPatrimonial().equals(validado.codigoPatrimonial());
            if (cambioCodigo && (motivoCambioCodigo == null || motivoCambioCodigo.isBlank())) {
                throw new ValidacionException("motivo", "Debe indicar el motivo del cambio de codigo patrimonial");
            }
            if (cambioCodigo && bienes.codigoUsado(validado.codigoPatrimonial())) {
                throw new ValidacionException("codigo patrimonial",
                        "El codigo ya fue utilizado por otro bien y no puede reciclarse");
            }
            Bien paraGuardar = validado.fotoPrincipal() == null && anterior.fotoPrincipal() != null
                    ? validado.comoBuilder().fotoPrincipal(anterior.fotoPrincipal()).build()
                    : validado;
            baseDatos.enTransaccion(c -> {
                bienes.actualizar(c, paraGuardar, login);
                if (cambioCodigo) {
                    bienes.registrarCodigoHistorial(c, validado.id(), anterior.codigoPatrimonial(),
                            motivoCambioCodigo, usuarioId);
                    movimientos.insertar(c, validado.id(), TipoMovimiento.CAMBIO_CODIGO, LocalDate.now(),
                            validado.ubicacionId(), validado.ubicacionId(), null, null,
                            "Cambio de codigo patrimonial de " + anterior.codigoPatrimonial() + " a "
                                    + validado.codigoPatrimonial() + ". Motivo: " + motivoCambioCodigo,
                            null, usuarioId);
                }
                return null;
            });
            auditar(cambioCodigo ? "CAMBIO_CODIGO_BIEN" : "ACTUALIZAR_BIEN", "bien", validado.id(),
                    validado.codigoPatrimonial() + " " + validado.nombre());
            return validado.id();
        }

        int id = baseDatos.enTransaccion(c -> {
            int nuevoId = bienes.insertar(c, validado.comoBuilder().creadoPor(login).build());
            bienes.registrarCodigoHistorial(c, nuevoId, validado.codigoPatrimonial(), "Codigo inicial", usuarioId);
            movimientos.insertar(c, nuevoId, TipoMovimiento.OTRO, LocalDate.now(), validado.ubicacionId(),
                    validado.ubicacionId(), null, null, "Incorporacion del bien al inventario", null, usuarioId);
            return nuevoId;
        });
        auditar("CREAR_BIEN", "bien", id, validado.codigoPatrimonial() + " " + validado.nombre());
        return id;
    }

    private Bien validar(Bien bien, boolean nuevo) {
        String codigo = Validadores.codigoPatrimonial(bien.codigoPatrimonial());
        if (bienes.existeCodigo(codigo, nuevo ? null : bien.id())) {
            throw new ValidacionException("codigo patrimonial", "Ya existe un bien con ese codigo patrimonial");
        }
        if (bienes.codigoUsado(codigo) && nuevo) {
            throw new ValidacionException("codigo patrimonial",
                    "El codigo fue usado por un bien anterior y no puede reciclarse");
        }
        if (bien.categoriaId() <= 0 || categorias.buscarPorId(bien.categoriaId()).isEmpty()) {
            throw new ValidacionException("categoria", "Debe seleccionar una categoria valida");
        }
        if (bien.ubicacionId() != null && ubicaciones.buscarPorId(bien.ubicacionId()).isEmpty()) {
            throw new ValidacionException("ubicacion", "La ubicacion seleccionada no existe");
        }
        validarPersona(bien.responsableUsoId(), "responsable de uso");
        validarPersona(bien.responsableAdminId(), "responsable administrativo");
        validarPersona(bien.responsablePatrimonialId(), "responsable patrimonial");
        LocalDate ingreso = Validadores.requeridoFecha(bien.fechaIngreso(), "fecha de ingreso");
        if (ingreso.isAfter(LocalDate.now())) {
            throw new ValidacionException("fecha de ingreso", "La fecha de ingreso no puede ser futura");
        }
        Validadores.requeridoNoNegativo(bien.valorAdquisicion(), "adquisicion");
        if (bien.estado() == EstadoBien.DESINCORPORADO && nuevo) {
            throw new ValidacionException("Un bien nuevo no puede registrarse como desincorporado");
        }
        return bien.comoBuilder()
                .codigoPatrimonial(codigo)
                .nombre(Validadores.requerido(bien.nombre(), "nombre del bien"))
                .descripcion(Texto.limpiar(bien.descripcion()))
                .marca(Texto.limpiar(bien.marca()))
                .modelo(Texto.limpiar(bien.modelo()))
                .serial(Texto.limpiar(bien.serial()))
                .color(Texto.limpiar(bien.color()))
                .material(Texto.limpiar(bien.material()))
                .dimensiones(Texto.limpiar(bien.dimensiones()))
                .fechaIngreso(ingreso)
                .numeroDocumentoAdquisicion(Texto.limpiar(bien.numeroDocumentoAdquisicion()))
                .proveedor(Texto.limpiar(bien.proveedor()))
                .observaciones(Texto.limpiar(bien.observaciones()))
                .build();
    }

    private void validarPersona(Integer personaId, String campo) {
        if (personaId != null && personas.buscarPorId(personaId).isEmpty()) {
            throw new ValidacionException(campo, "El " + campo + " seleccionado no existe");
        }
    }

    public void actualizarCondicion(int bienId, com.ven911.sigep.domain.CondicionFisica condicion) {
        exigir(Permiso.BIENES_EDITAR);
        bienes.actualizarCondicion(bienId, condicion, usuarioActual().usuario());
        auditar("ACTUALIZAR_CONDICION", "bien", bienId, "Condicion: " + condicion.name());
    }

    public List<Bien> dePersona(int personaId) {
        exigir(Permiso.BIENES_VER);
        return bienes.dePersona(personaId);
    }
}
