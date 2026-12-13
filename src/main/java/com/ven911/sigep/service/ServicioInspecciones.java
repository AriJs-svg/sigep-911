package com.ven911.sigep.service;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.CondicionFisica;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.Inspeccion;
import com.ven911.sigep.domain.ResultadoInspeccion;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.InspeccionRepositorio;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.time.LocalDate;
import java.util.List;

public final class ServicioInspecciones extends ServicioBase {

    private final InspeccionRepositorio inspecciones;
    private final BienRepositorio bienes;
    private final MovimientoRepositorio movimientos;
    private final EstadoBienOperativo estadoOperativo;
    private final BaseDatos baseDatos;

    public ServicioInspecciones(InspeccionRepositorio inspecciones, BienRepositorio bienes,
                                MovimientoRepositorio movimientos, EstadoBienOperativo estadoOperativo,
                                BaseDatos baseDatos, ServicioAuditoria auditoria) {
        super(auditoria);
        this.inspecciones = inspecciones;
        this.bienes = bienes;
        this.movimientos = movimientos;
        this.estadoOperativo = estadoOperativo;
        this.baseDatos = baseDatos;
    }

    public List<Inspeccion> listar(Integer bienId, ResultadoInspeccion resultado, String texto) {
        exigir(Permiso.INSPECCIONES_VER);
        return inspecciones.listar(bienId, resultado, texto);
    }

    public List<Inspeccion> porBien(int bienId) {
        exigir(Permiso.INSPECCIONES_VER);
        return inspecciones.porBien(bienId);
    }

    public int registrar(int bienId, LocalDate fecha, String inspector, CondicionFisica condicion,
                         String hallazgos, ResultadoInspeccion resultado, LocalDate proxima) {
        exigir(Permiso.INSPECCIONES_GESTIONAR);
        Bien bien = bienes.buscarPorId(bienId)
                .orElseThrow(() -> new ValidacionException("No existe el bien indicado"));
        if (bien.estado() == EstadoBien.DESINCORPORADO) {
            throw new ValidacionException("No se puede inspeccionar un bien desincorporado");
        }
        LocalDate f = Validadores.requeridoFecha(fecha, "fecha de inspeccion");
        if (f.isAfter(LocalDate.now())) {
            throw new ValidacionException("fecha", "La fecha de inspeccion no puede ser futura");
        }
        if (proxima != null && !proxima.isAfter(f)) {
            throw new ValidacionException("proxima inspeccion", "La proxima inspeccion debe ser posterior");
        }
        if (condicion == null || resultado == null) {
            throw new ValidacionException("Debe registrar la condicion encontrada y el resultado");
        }
        String login = usuarioActual().usuario();
        int usuarioId = usuarioActual().id();
        int id = baseDatos.enTransaccion(c -> {
            int nuevoId = inspecciones.insertar(c, bienId, f, Validadores.requerido(inspector, "inspector"),
                    condicion, Texto.limpiar(hallazgos), resultado, proxima, usuarioId);
            bienes.actualizarCondicion(c, bienId, condicion, login);
            if (bien.estado() == EstadoBien.PENDIENTE_INSPECCION) {
                bienes.cambiarEstado(c, bienId, estadoOperativo.calcular(bienId), login);
            }
            movimientos.insertar(c, bienId, TipoMovimiento.INSPECCION, f, null, null, null, null,
                    "Inspeccion " + resultado.etiqueta() + ". " + (hallazgos == null ? "" : hallazgos),
                    "Inspeccion #" + nuevoId, usuarioId);
            return nuevoId;
        });
        auditar("REGISTRAR_INSPECCION", "inspeccion", id, bien.codigoPatrimonial() + " · " + resultado.etiqueta());
        return id;
    }
}
