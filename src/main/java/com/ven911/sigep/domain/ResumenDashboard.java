package com.ven911.sigep.domain;

import java.math.BigDecimal;
import java.util.List;

/** Datos agregados que alimentan el dashboard. Todos provienen de la base de datos. */
public record ResumenDashboard(
        long totalBienes,
        long activos,
        long enMantenimiento,
        long pendientesInspeccion,
        long asignados,
        long enPrestamo,
        long desincorporacionesPendientes,
        long inspeccionesProximas,
        long mantenimientosProximos,
        BigDecimal valorTotal,
        List<Movimiento> movimientosRecientes,
        List<Bien> ultimasIncorporaciones,
        List<Alerta> alertas) {

    public record Alerta(String tipo, String titulo, String detalle, Severidad severidad) {
    }

    public enum Severidad {
        ALTA, MEDIA, BAJA
    }
}
