package com.ven911.sigep.service;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.CondicionFisica;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.EstadoMantenimiento;
import com.ven911.sigep.domain.Mantenimiento;
import com.ven911.sigep.domain.TipoMantenimiento;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.MantenimientoRepositorio;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ServicioMantenimiento extends ServicioBase {

    private final MantenimientoRepositorio mantenimientos;
    private final BienRepositorio bienes;
    private final MovimientoRepositorio movimientos;
    private final EstadoBienOperativo estadoOperativo;
    private final BaseDatos baseDatos;

    public ServicioMantenimiento(MantenimientoRepositorio mantenimientos, BienRepositorio bienes,
                                 MovimientoRepositorio movimientos, EstadoBienOperativo estadoOperativo,
                                 BaseDatos baseDatos, ServicioAuditoria auditoria) {
        super(auditoria);
        this.mantenimientos = mantenimientos;
        this.bienes = bienes;
        this.movimientos = movimientos;
        this.estadoOperativo = estadoOperativo;
        this.baseDatos = baseDatos;
    }

    public List<Mantenimiento> listar(Integer bienId, EstadoMantenimiento estado, TipoMantenimiento tipo,
                                      String texto) {
        exigir(Permiso.MANTENIMIENTO_VER);
        return mantenimientos.listar(bienId, estado, tipo, texto);
    }

    public List<Mantenimiento> porBien(int bienId) {
        exigir(Permiso.MANTENIMIENTO_VER);
        return mantenimientos.porBien(bienId);
    }

    public int programar(int bienId, TipoMantenimiento tipo, String descripcion, String proveedor, BigDecimal costo,
                         LocalDate fechaProgramada) {
        exigir(Permiso.MANTENIMIENTO_GESTIONAR);
        if (tipo == null) {
            throw new ValidacionException("tipo", "Debe seleccionar el tipo de mantenimiento");
        }
        Bien bien = bienes.buscarPorId(bienId)
                .orElseThrow(() -> new ValidacionException("No existe el bien indicado"));
        if (bien.estado() == EstadoBien.DESINCORPORADO) {
            throw new ValidacionException("No se puede programar mantenimiento a un bien desincorporado");
        }
        if (mantenimientos.hayActivo(bienId)) {
            throw new ValidacionException("El bien ya tiene un mantenimiento programado o en proceso");
        }
        Validadores.requeridoNoNegativo(costo, "costo");
        LocalDate fecha = fechaProgramada == null ? LocalDate.now() : fechaProgramada;
        String login = usuarioActual().usuario();
        int usuarioId = usuarioActual().id();
        int id = baseDatos.enTransaccion(c -> {
            int nuevoId = mantenimientos.insertar(c, bienId, tipo, Validadores.requerido(descripcion, "descripcion"),
                    Texto.limpiar(proveedor), costo, fecha, EstadoMantenimiento.PROGRAMADO, usuarioId);
            bienes.cambiarEstado(c, bienId, EstadoBien.EN_MANTENIMIENTO, login);
            movimientos.insertar(c, bienId, TipoMovimiento.MANTENIMIENTO, fecha, bien.ubicacionId(),
                    bien.ubicacionId(), null, null, "Mantenimiento " + tipo.etiqueta() + " programado: " + descripcion,
                    "Mantenimiento #" + nuevoId, usuarioId);
            return nuevoId;
        });
        auditar("PROGRAMAR_MANTENIMIENTO", "mantenimiento", id, bien.codigoPatrimonial() + " · " + tipo.etiqueta());
        return id;
    }

    public void iniciar(int id) {
        exigir(Permiso.MANTENIMIENTO_GESTIONAR);
        Mantenimiento m = mantenimientos.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el mantenimiento indicado"));
        if (m.estado() != EstadoMantenimiento.PROGRAMADO) {
            throw new ValidacionException("Solo se puede iniciar un mantenimiento programado");
        }
        mantenimientos.cambiarEstado(id, EstadoMantenimiento.EN_PROCESO, "Trabajos iniciados");
        auditar("INICIAR_MANTENIMIENTO", "mantenimiento", id, m.bienCodigo());
    }

    public void finalizar(int id, LocalDate fechaEjecucion, String resultado, BigDecimal costo,
                          CondicionFisica condicionFinal) {
        exigir(Permiso.MANTENIMIENTO_GESTIONAR);
        Mantenimiento m = mantenimientos.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el mantenimiento indicado"));
        if (m.estado() == EstadoMantenimiento.FINALIZADO || m.estado() == EstadoMantenimiento.CANCELADO) {
            throw new ValidacionException("El mantenimiento ya esta cerrado");
        }
        LocalDate fecha = fechaEjecucion == null ? LocalDate.now() : fechaEjecucion;
        if (fecha.isAfter(LocalDate.now())) {
            throw new ValidacionException("fecha de ejecucion", "La fecha de ejecucion no puede ser futura");
        }
        if (condicionFinal == null) {
            throw new ValidacionException("condicion", "Debe indicar la condicion final del bien");
        }
        Validadores.requeridoNoNegativo(costo, "costo");
        String login = usuarioActual().usuario();
        int usuarioId = usuarioActual().id();
        baseDatos.enTransaccion(c -> {
            mantenimientos.finalizar(c, id, fecha, Validadores.requerido(resultado, "resultado"), costo);
            bienes.actualizarCondicion(c, m.bienId(), condicionFinal, login);
            bienes.cambiarEstado(c, m.bienId(), estadoOperativo.calcular(m.bienId()), login);
            movimientos.insertar(c, m.bienId(), TipoMovimiento.MANTENIMIENTO, fecha, null, null, null, null,
                    "Mantenimiento finalizado: " + resultado, "Mantenimiento #" + id, usuarioId);
            return null;
        });
        auditar("FINALIZAR_MANTENIMIENTO", "mantenimiento", id, m.bienCodigo() + " · " + resultado);
    }

    public void cancelar(int id, String motivo) {
        exigir(Permiso.MANTENIMIENTO_GESTIONAR);
        Mantenimiento m = mantenimientos.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el mantenimiento indicado"));
        if (m.estado() == EstadoMantenimiento.FINALIZADO || m.estado() == EstadoMantenimiento.CANCELADO) {
            throw new ValidacionException("El mantenimiento ya esta cerrado");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new ValidacionException("motivo", "Debe indicar el motivo de la cancelacion");
        }
        String login = usuarioActual().usuario();
        baseDatos.enTransaccion(c -> {
            mantenimientos.cambiarEstado(c, id, EstadoMantenimiento.CANCELADO, motivo);
            if (!mantenimientos.hayActivo(c, m.bienId(), id)) {
                bienes.cambiarEstado(c, m.bienId(), estadoOperativo.calcular(c, m.bienId(), null, null), login);
            }
            return null;
        });
        auditar("CANCELAR_MANTENIMIENTO", "mantenimiento", id, m.bienCodigo() + " · " + motivo);
    }
}
