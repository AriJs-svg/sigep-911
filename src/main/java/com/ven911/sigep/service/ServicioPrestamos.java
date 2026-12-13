package com.ven911.sigep.service;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.EstadoPrestamo;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.Prestamo;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.domain.TipoPrestamo;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.repository.PersonaRepositorio;
import com.ven911.sigep.repository.PrestamoRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.time.LocalDate;
import java.util.List;

public final class ServicioPrestamos extends ServicioBase {

    private final PrestamoRepositorio prestamos;
    private final BienRepositorio bienes;
    private final PersonaRepositorio personas;
    private final MovimientoRepositorio movimientos;
    private final EstadoBienOperativo estadoOperativo;
    private final BaseDatos baseDatos;

    public ServicioPrestamos(PrestamoRepositorio prestamos, BienRepositorio bienes, PersonaRepositorio personas,
                             MovimientoRepositorio movimientos, EstadoBienOperativo estadoOperativo,
                             BaseDatos baseDatos, ServicioAuditoria auditoria) {
        super(auditoria);
        this.prestamos = prestamos;
        this.bienes = bienes;
        this.personas = personas;
        this.movimientos = movimientos;
        this.estadoOperativo = estadoOperativo;
        this.baseDatos = baseDatos;
    }

    public List<Prestamo> listar(Integer bienId, EstadoPrestamo estado, String texto) {
        exigir(Permiso.PRESTAMOS_VER);
        return prestamos.listar(bienId, estado, texto);
    }

    public List<Prestamo> porBien(int bienId) {
        exigir(Permiso.PRESTAMOS_VER);
        return prestamos.porBien(bienId);
    }

    public int solicitar(int bienId, int personaId, TipoPrestamo tipo, LocalDate inicio, LocalDate fin,
                         String condiciones, String observaciones) {
        exigir(Permiso.PRESTAMOS_CREAR);
        Bien bien = bienes.buscarPorId(bienId)
                .orElseThrow(() -> new ValidacionException("No existe el bien indicado"));
        if (bien.estado() == EstadoBien.DESINCORPORADO || bien.estado() == EstadoBien.EXTRAVIADO) {
            throw new ValidacionException("No se puede prestar un bien desincorporado o extraviado");
        }
        Persona persona = personas.buscarPorId(personaId)
                .orElseThrow(() -> new ValidacionException("No existe la persona indicada"));
        if (!persona.activo()) {
            throw new ValidacionException("La persona seleccionada esta inactiva");
        }
        if (prestamos.hayVigente(bienId)) {
            throw new ValidacionException("El bien ya tiene un prestamo o comodato vigente");
        }
        if (tipo == null) {
            throw new ValidacionException("tipo", "Debe seleccionar prestamo o comodato");
        }
        LocalDate fInicio = Validadores.requeridoFecha(inicio, "fecha de inicio");
        LocalDate fFin = Validadores.requeridoFecha(fin, "fecha de devolucion prevista");
        if (!fFin.isAfter(fInicio)) {
            throw new ValidacionException("fecha fin", "La devolucion prevista debe ser posterior al inicio");
        }
        boolean aprobar = SesionActual.actual().puede(Permiso.PRESTAMOS_APROBAR);
        String login = usuarioActual().usuario();
        int usuarioId = usuarioActual().id();
        int id = baseDatos.enTransaccion(c -> {
            int nuevoId = prestamos.insertar(c, bienId, personaId, tipo, fInicio, fFin, Texto.limpiar(condiciones),
                    Texto.limpiar(observaciones), usuarioId);
            if (aprobar) {
                prestamos.aprobar(c, nuevoId);
                bienes.cambiarEstado(c, bienId, EstadoBien.EN_PRESTAMO, login);
                movimientos.insertar(c, bienId, TipoMovimiento.PRESTAMO, fInicio, null, null, null, personaId,
                        tipo.etiqueta() + " otorgado a " + persona.nombreCompleto(), "Prestamo #" + nuevoId, usuarioId);
            }
            return nuevoId;
        });
        auditar(aprobar ? "CREAR_PRESTAMO" : "SOLICITAR_PRESTAMO", "prestamo", id,
                tipo.etiqueta() + " · " + bien.codigoPatrimonial() + " · " + persona.nombreCompleto());
        return id;
    }

    public void aprobar(int id) {
        exigir(Permiso.PRESTAMOS_APROBAR);
        Prestamo p = prestamos.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el prestamo indicado"));
        if (p.estado() != EstadoPrestamo.SOLICITADO) {
            throw new ValidacionException("Solo se pueden aprobar solicitudes pendientes");
        }
        String login = usuarioActual().usuario();
        baseDatos.enTransaccion(c -> {
            prestamos.aprobar(c, id);
            bienes.cambiarEstado(c, p.bienId(), EstadoBien.EN_PRESTAMO, login);
            movimientos.insertar(c, p.bienId(), TipoMovimiento.PRESTAMO, LocalDate.now(), null, null, null,
                    p.personaId(), p.tipo().etiqueta() + " aprobado a " + p.personaNombre(),
                    "Prestamo #" + id, usuarioActual().id());
            return null;
        });
        auditar("APROBAR_PRESTAMO", "prestamo", id, p.bienCodigo() + " · " + p.personaNombre());
    }

    public void devolver(int id, LocalDate fechaDevolucion, String observaciones) {
        exigir(Permiso.PRESTAMOS_CERRAR);
        Prestamo p = prestamos.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el prestamo indicado"));
        if (p.estado() != EstadoPrestamo.VIGENTE) {
            throw new ValidacionException("Solo se pueden devolver prestamos vigentes");
        }
        LocalDate fecha = Validadores.requeridoFecha(fechaDevolucion, "fecha de devolucion");
        if (fecha.isBefore(p.fechaInicio())) {
            throw new ValidacionException("fecha de devolucion", "La devolucion no puede ser anterior al inicio");
        }
        String login = usuarioActual().usuario();
        baseDatos.enTransaccion(c -> {
            prestamos.devolver(c, id, fecha, Texto.limpiar(observaciones));
            bienes.cambiarEstado(c, p.bienId(), estadoOperativo.calcular(c, p.bienId(), null, id), login);
            movimientos.insertar(c, p.bienId(), TipoMovimiento.DEVOLUCION_PRESTAMO, fecha, null, null,
                    p.personaId(), null, "Devolucion de " + p.tipo().etiqueta().toLowerCase(),
                    "Prestamo #" + id, usuarioActual().id());
            return null;
        });
        auditar("DEVOLVER_PRESTAMO", "prestamo", id, p.bienCodigo() + " · " + p.personaNombre());
    }

    public void cancelar(int id, String motivo) {
        exigir(Permiso.PRESTAMOS_CERRAR);
        Prestamo p = prestamos.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el prestamo indicado"));
        if (p.estado() != EstadoPrestamo.SOLICITADO) {
            throw new ValidacionException("Solo se pueden cancelar solicitudes pendientes");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new ValidacionException("motivo", "Debe indicar el motivo de la cancelacion");
        }
        prestamos.cancelar(id, motivo);
        auditar("CANCELAR_PRESTAMO", "prestamo", id, p.bienCodigo() + " · " + motivo);
    }
}
