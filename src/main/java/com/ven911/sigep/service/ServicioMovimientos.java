package com.ven911.sigep.service;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.Movimiento;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.repository.UbicacionRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.time.LocalDate;
import java.util.List;

public final class ServicioMovimientos extends ServicioBase {

    private final MovimientoRepositorio movimientos;
    private final BienRepositorio bienes;
    private final UbicacionRepositorio ubicaciones;
    private final BaseDatos baseDatos;

    public ServicioMovimientos(MovimientoRepositorio movimientos, BienRepositorio bienes,
                               UbicacionRepositorio ubicaciones, BaseDatos baseDatos, ServicioAuditoria auditoria) {
        super(auditoria);
        this.movimientos = movimientos;
        this.bienes = bienes;
        this.ubicaciones = ubicaciones;
        this.baseDatos = baseDatos;
    }

    public List<Movimiento> listar(Integer bienId, TipoMovimiento tipo, LocalDate desde, LocalDate hasta,
                                   String texto) {
        exigir(Permiso.MOVIMIENTOS_VER);
        return movimientos.listar(bienId, tipo, desde, hasta, texto);
    }

    public List<Movimiento> porBien(int bienId) {
        exigir(Permiso.MOVIMIENTOS_VER);
        return movimientos.porBien(bienId);
    }

    public int registrar(int bienId, TipoMovimiento tipo, LocalDate fecha, Integer ubicacionDestino,
                         Integer personaDestino, String motivo, String referencia) {
        exigir(Permiso.MOVIMIENTOS_REGISTRAR);
        if (tipo == null) {
            throw new ValidacionException("tipo", "Debe seleccionar el tipo de movimiento");
        }
        if (tipo == TipoMovimiento.CAMBIO_CODIGO || tipo == TipoMovimiento.DESINCORPORACION) {
            throw new ValidacionException("tipo",
                    "Este tipo de movimiento se genera automaticamente desde su modulo correspondiente");
        }
        Bien bien = bienes.buscarPorId(bienId)
                .orElseThrow(() -> new ValidacionException("No existe el bien indicado"));
        if (bien.estado() == EstadoBien.DESINCORPORADO) {
            throw new ValidacionException("No se pueden registrar movimientos de bienes desincorporados");
        }
        LocalDate f = Validadores.requeridoFecha(fecha, "fecha del movimiento");
        if (f.isAfter(LocalDate.now())) {
            throw new ValidacionException("fecha", "La fecha del movimiento no puede ser futura");
        }
        if (f.isBefore(bien.fechaIngreso())) {
            throw new ValidacionException("fecha", "La fecha no puede ser anterior al ingreso del bien");
        }
        String detalle = Validadores.requerido(motivo, "motivo del movimiento");
        Integer destino = ubicacionDestino;
        if (tipo == TipoMovimiento.TRASLADO) {
            if (destino == null || ubicaciones.buscarPorId(destino).isEmpty()) {
                throw new ValidacionException("ubicacion destino", "Debe seleccionar la ubicacion de destino");
            }
            if (destino.equals(bien.ubicacionId())) {
                throw new ValidacionException("ubicacion destino", "El bien ya se encuentra en esa ubicacion");
            }
        }
        Integer origen = bien.ubicacionId();
        int usuarioId = usuarioActual().id();
        int id = baseDatos.enTransaccion(c -> {
            int nuevoId = movimientos.insertar(c, bienId, tipo, f, origen, destino, null, personaDestino,
                    detalle, Texto.limpiar(referencia), usuarioId);
            if (tipo == TipoMovimiento.TRASLADO) {
                bienes.actualizarUbicacion(c, bienId, destino, usuarioActual().usuario());
            }
            return nuevoId;
        });
        auditar("REGISTRAR_MOVIMIENTO", "movimiento", id,
                tipo.etiqueta() + " · " + bien.codigoPatrimonial() + " · " + detalle);
        return id;
    }
}
