package com.ven911.sigep.service;

import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.repository.AsignacionRepositorio;
import com.ven911.sigep.repository.PrestamoRepositorio;

import java.sql.Connection;
import java.sql.SQLException;

/** Estado operativo que corresponde a un bien segun sus prestamos y asignaciones vigentes. */
public final class EstadoBienOperativo {

    private final AsignacionRepositorio asignaciones;
    private final PrestamoRepositorio prestamos;

    public EstadoBienOperativo(AsignacionRepositorio asignaciones, PrestamoRepositorio prestamos) {
        this.asignaciones = asignaciones;
        this.prestamos = prestamos;
    }

    public EstadoBien calcular(int bienId) {
        if (prestamos.hayPrestado(bienId)) {
            return EstadoBien.EN_PRESTAMO;
        }
        if (asignaciones.hayVigente(bienId)) {
            return EstadoBien.ASIGNADO;
        }
        return EstadoBien.ACTIVO;
    }

    /** Variante transaccional: excluye los registros que se estan cerrando en la misma transaccion. */
    public EstadoBien calcular(Connection c, int bienId, Integer excluirAsignacion, Integer excluirPrestamo)
            throws SQLException {
        if (prestamos.hayPrestado(c, bienId, excluirPrestamo == null ? -1 : excluirPrestamo)) {
            return EstadoBien.EN_PRESTAMO;
        }
        if (asignaciones.hayVigente(c, bienId, excluirAsignacion == null ? -1 : excluirAsignacion)) {
            return EstadoBien.ASIGNADO;
        }
        return EstadoBien.ACTIVO;
    }
}
