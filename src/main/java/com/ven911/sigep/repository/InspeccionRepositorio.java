package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.domain.CondicionFisica;
import com.ven911.sigep.domain.Inspeccion;
import com.ven911.sigep.domain.ResultadoInspeccion;
import com.ven911.sigep.util.Fechas;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class InspeccionRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT i.id, i.bien_id, b.codigo_patrimonial, b.nombre AS bien_nombre, i.fecha, i.inspector,
                   i.condicion_encontrada, i.hallazgos, i.resultado, i.proxima_fecha,
                   u.nombre_completo AS usuario, i.creado_en
            FROM inspeccion i
            JOIN bien b ON b.id = i.bien_id
            JOIN usuario u ON u.id = i.usuario_id
            """;

    public InspeccionRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Inspeccion mapear(ResultSet rs) throws SQLException {
        return new Inspeccion(rs.getInt("id"), rs.getInt("bien_id"), rs.getString("codigo_patrimonial"),
                rs.getString("bien_nombre"), fecha(rs, "fecha"), rs.getString("inspector"),
                CondicionFisica.valueOf(rs.getString("condicion_encontrada")), rs.getString("hallazgos"),
                ResultadoInspeccion.valueOf(rs.getString("resultado")), fecha(rs, "proxima_fecha"),
                rs.getString("usuario"), fechaHora(rs, "creado_en"));
    }

    public List<Inspeccion> listar(Integer bienId, ResultadoInspeccion resultado, String texto) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (bienId != null) {
            sql.append(" AND i.bien_id = ?");
            p.add(bienId);
        }
        if (resultado != null) {
            sql.append(" AND i.resultado = ?");
            p.add(resultado);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (b.codigo_patrimonial LIKE ? OR b.nombre LIKE ? OR i.inspector LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            for (int i = 0; i < 3; i++) {
                p.add(patron);
            }
        }
        sql.append(" ORDER BY i.fecha DESC, i.id DESC");
        return consultar(sql.toString(), InspeccionRepositorio::mapear, p.toArray());
    }

    public List<Inspeccion> porBien(int bienId) {
        return consultar(SELECT + " WHERE i.bien_id = ? ORDER BY i.fecha DESC", InspeccionRepositorio::mapear, bienId);
    }

    public int insertar(int bienId, LocalDate fecha, String inspector, CondicionFisica condicion,
                        String hallazgos, ResultadoInspeccion resultado, LocalDate proxima, int usuarioId) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, bienId, fecha, inspector, condicion, hallazgos, resultado, proxima, usuarioId);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la inspeccion", e);
        }
    }

    public int insertar(Connection c, int bienId, LocalDate fecha, String inspector, CondicionFisica condicion,
                        String hallazgos, ResultadoInspeccion resultado, LocalDate proxima, int usuarioId)
            throws SQLException {
        return (int) insertar(c, """
                        INSERT INTO inspeccion (bien_id, fecha, inspector, condicion_encontrada, hallazgos,
                                                resultado, proxima_fecha, usuario_id, creado_en)
                        VALUES (?,?,?,?,?,?,?,?,?)
                        """, bienId, fecha, inspector, condicion, hallazgos, resultado, proxima, usuarioId,
                Fechas.texto(LocalDateTime.now()));
    }

    public long contarProximas(LocalDate desde, LocalDate hasta) {
        return contar("""
                SELECT COUNT(*) FROM (
                    SELECT bien_id, MAX(proxima_fecha) AS proxima FROM inspeccion
                    WHERE proxima_fecha IS NOT NULL GROUP BY bien_id
                ) WHERE proxima BETWEEN ? AND ?
                """, desde, hasta);
    }

    public List<Object[]> proximas(LocalDate hasta) {
        return consultar("""
                SELECT b.codigo_patrimonial, b.nombre, MAX(i.proxima_fecha) AS proxima
                FROM inspeccion i JOIN bien b ON b.id = i.bien_id
                WHERE i.proxima_fecha IS NOT NULL AND b.activo = 1
                GROUP BY i.bien_id HAVING proxima <= ? ORDER BY proxima
                """, rs -> new Object[]{rs.getString(1), rs.getString(2), rs.getString(3)}, hasta);
    }

    public List<Object[]> resumenResultados() {
        return consultar("SELECT resultado, COUNT(*) FROM inspeccion GROUP BY resultado",
                rs -> new Object[]{rs.getString(1), rs.getLong(2)});
    }
}
