package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.ResumenDashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Consultas agregadas del dashboard y de las alertas administrativas. */
public final class DashboardRepositorio extends RepositorioBase {

    public record Conteos(long totalBienes, long activos, long enMantenimiento, long pendientesInspeccion,
                          long asignados, long enPrestamo, long desincorporacionesPendientes,
                          long inspeccionesProximas, long mantenimientosProximos, long prestamosVencidos,
                          long expedientesAbiertos, BigDecimal valorTotal) {
    }

    public DashboardRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    public Conteos conteos(int diasAlerta) {
        LocalDate hoy = LocalDate.now();
        String sql = """
                SELECT
                  (SELECT COUNT(*) FROM bien WHERE activo = 1),
                  (SELECT COUNT(*) FROM bien WHERE activo = 1 AND estado = 'ACTIVO'),
                  (SELECT COUNT(*) FROM bien WHERE activo = 1 AND estado = 'EN_MANTENIMIENTO'),
                  (SELECT COUNT(*) FROM bien WHERE activo = 1 AND estado = 'PENDIENTE_INSPECCION'),
                  (SELECT COUNT(*) FROM bien WHERE activo = 1 AND estado = 'ASIGNADO'),
                  (SELECT COUNT(*) FROM bien WHERE activo = 1 AND estado = 'EN_PRESTAMO'),
                  (SELECT COUNT(*) FROM desincorporacion WHERE estado IN ('SOLICITADA','EN_REVISION')),
                  (SELECT COUNT(*) FROM (
                       SELECT bien_id, MAX(proxima_fecha) AS proxima FROM inspeccion
                       WHERE proxima_fecha IS NOT NULL GROUP BY bien_id
                   ) WHERE proxima BETWEEN ? AND ?),
                  (SELECT COUNT(*) FROM mantenimiento WHERE estado IN ('PROGRAMADO','EN_PROCESO')
                       AND fecha_programada BETWEEN ? AND ?),
                  (SELECT COUNT(*) FROM prestamo WHERE estado = 'VIGENTE' AND fecha_fin_prevista < ?),
                  (SELECT COUNT(*) FROM expediente WHERE estado IN ('ABIERTO','EN_REVISION')),
                  (SELECT COALESCE(SUM(valor_adquisicion),0) FROM bien WHERE activo = 1 AND estado <> 'DESINCORPORADO')
                """;
        return consultarUno(sql, rs -> new Conteos(
                        rs.getLong(1), rs.getLong(2), rs.getLong(3), rs.getLong(4), rs.getLong(5),
                        rs.getLong(6), rs.getLong(7), rs.getLong(8), rs.getLong(9), rs.getLong(10),
                        rs.getLong(11), BigDecimal.valueOf(rs.getDouble(12))),
                hoy, hoy.plusDays(diasAlerta), hoy, hoy.plusDays(diasAlerta), hoy)
                .orElse(new Conteos(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, BigDecimal.ZERO));
    }

    public List<ResumenDashboard.Alerta> alertas(int diasInspeccion, int diasMantenimiento) {
        LocalDate hoy = LocalDate.now();
        List<ResumenDashboard.Alerta> alertas = new ArrayList<>();
        consultar("""
                SELECT b.codigo_patrimonial, b.nombre, MAX(i.proxima_fecha)
                FROM inspeccion i JOIN bien b ON b.id = i.bien_id
                WHERE i.proxima_fecha IS NOT NULL AND b.activo = 1
                GROUP BY i.bien_id HAVING MAX(i.proxima_fecha) <= ? ORDER BY 3
                """, rs -> {
            String fecha = rs.getString(3);
            boolean vencida = fecha.compareTo(hoy.toString()) < 0;
            alertas.add(new ResumenDashboard.Alerta("INSPECCION",
                    (vencida ? "Inspeccion vencida: " : "Inspeccion proxima: ") + rs.getString(1),
                    rs.getString(2) + " · programada para " + fecha,
                    vencida ? ResumenDashboard.Severidad.ALTA : ResumenDashboard.Severidad.MEDIA));
            return null;
        }, hoy.plusDays(diasInspeccion));
        consultar("""
                SELECT b.codigo_patrimonial, b.nombre, m.fecha_programada
                FROM mantenimiento m JOIN bien b ON b.id = m.bien_id
                WHERE m.estado IN ('PROGRAMADO','EN_PROCESO') AND m.fecha_programada IS NOT NULL
                  AND m.fecha_programada <= ? ORDER BY m.fecha_programada
                """, rs -> {
            String fecha = rs.getString(3);
            boolean vencido = fecha.compareTo(hoy.toString()) < 0;
            alertas.add(new ResumenDashboard.Alerta("MANTENIMIENTO",
                    (vencido ? "Mantenimiento atrasado: " : "Mantenimiento proximo: ") + rs.getString(1),
                    rs.getString(2) + " · " + fecha,
                    vencido ? ResumenDashboard.Severidad.ALTA : ResumenDashboard.Severidad.BAJA));
            return null;
        }, hoy.plusDays(diasMantenimiento));
        consultar("""
                SELECT b.codigo_patrimonial, b.nombre, pr.fecha_fin_prevista
                FROM prestamo pr JOIN bien b ON b.id = pr.bien_id
                WHERE pr.estado = 'VIGENTE' AND pr.fecha_fin_prevista < ? ORDER BY pr.fecha_fin_prevista
                """, rs -> {
            alertas.add(new ResumenDashboard.Alerta("PRESTAMO", "Prestamo vencido: " + rs.getString(1),
                    rs.getString(2) + " · debio devolverse el " + rs.getString(3),
                    ResumenDashboard.Severidad.ALTA));
            return null;
        }, hoy);
        consultar("""
                SELECT b.codigo_patrimonial, b.nombre, d.fecha_solicitud
                FROM desincorporacion d JOIN bien b ON b.id = d.bien_id
                WHERE d.estado IN ('SOLICITADA','EN_REVISION') ORDER BY d.fecha_solicitud
                """, rs -> {
            alertas.add(new ResumenDashboard.Alerta("DESINCORPORACION",
                    "Desincorporacion pendiente: " + rs.getString(1),
                    rs.getString(2) + " · solicitada el " + rs.getString(3),
                    ResumenDashboard.Severidad.MEDIA));
            return null;
        });
        return alertas;
    }
}
