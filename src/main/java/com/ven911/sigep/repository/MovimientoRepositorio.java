package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.domain.Movimiento;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.util.Fechas;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class MovimientoRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT m.id, m.bien_id, b.codigo_patrimonial, b.nombre AS bien_nombre, m.tipo, m.fecha,
                   m.ubicacion_origen_id, uo.nombre AS ubicacion_origen,
                   m.ubicacion_destino_id, ud.nombre AS ubicacion_destino,
                   m.persona_origen_id, TRIM(po.nombres || ' ' || po.apellidos) AS persona_origen,
                   m.persona_destino_id, TRIM(pd.nombres || ' ' || pd.apellidos) AS persona_destino,
                   m.motivo, m.referencia, us.nombre_completo AS usuario, m.creado_en
            FROM movimiento m
            JOIN bien b ON b.id = m.bien_id
            LEFT JOIN ubicacion uo ON uo.id = m.ubicacion_origen_id
            LEFT JOIN ubicacion ud ON ud.id = m.ubicacion_destino_id
            LEFT JOIN persona po ON po.id = m.persona_origen_id
            LEFT JOIN persona pd ON pd.id = m.persona_destino_id
            JOIN usuario us ON us.id = m.usuario_id
            """;

    public MovimientoRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Movimiento mapear(ResultSet rs) throws SQLException {
        return new Movimiento(rs.getInt("id"), rs.getInt("bien_id"), rs.getString("codigo_patrimonial"),
                rs.getString("bien_nombre"), TipoMovimiento.valueOf(rs.getString("tipo")), fecha(rs, "fecha"),
                enteroNulo(rs, "ubicacion_origen_id"), rs.getString("ubicacion_origen"),
                enteroNulo(rs, "ubicacion_destino_id"), rs.getString("ubicacion_destino"),
                enteroNulo(rs, "persona_origen_id"), rs.getString("persona_origen"),
                enteroNulo(rs, "persona_destino_id"), rs.getString("persona_destino"),
                rs.getString("motivo"), rs.getString("referencia"), rs.getString("usuario"),
                fechaHora(rs, "creado_en"));
    }

    public List<Movimiento> listar(Integer bienId, TipoMovimiento tipo, LocalDate desde, LocalDate hasta,
                                   String texto) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (bienId != null) {
            sql.append(" AND m.bien_id = ?");
            p.add(bienId);
        }
        if (tipo != null) {
            sql.append(" AND m.tipo = ?");
            p.add(tipo);
        }
        if (desde != null) {
            sql.append(" AND m.fecha >= ?");
            p.add(desde);
        }
        if (hasta != null) {
            sql.append(" AND m.fecha <= ?");
            p.add(hasta);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (b.codigo_patrimonial LIKE ? OR b.nombre LIKE ? OR m.motivo LIKE ? OR m.referencia LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            for (int i = 0; i < 4; i++) {
                p.add(patron);
            }
        }
        sql.append(" ORDER BY m.fecha DESC, m.id DESC");
        return consultar(sql.toString(), MovimientoRepositorio::mapear, p.toArray());
    }

    public List<Movimiento> porBien(int bienId) {
        return consultar(SELECT + " WHERE m.bien_id = ? ORDER BY m.fecha DESC, m.id DESC",
                MovimientoRepositorio::mapear, bienId);
    }

    public List<Movimiento> recientes(int limite) {
        return consultar(SELECT + " ORDER BY m.creado_en DESC, m.id DESC LIMIT ?",
                MovimientoRepositorio::mapear, limite);
    }

    public int insertar(int bienId, TipoMovimiento tipo, LocalDate fecha, Integer origen, Integer destino,
                        Integer personaOrigen, Integer personaDestino, String motivo, String referencia,
                        int usuarioId) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, bienId, tipo, fecha, origen, destino, personaOrigen, personaDestino, motivo,
                    referencia, usuarioId);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el movimiento", e);
        }
    }

    public int insertar(Connection c, int bienId, TipoMovimiento tipo, LocalDate fecha, Integer origen,
                        Integer destino, Integer personaOrigen, Integer personaDestino, String motivo,
                        String referencia, int usuarioId) throws SQLException {
        return (int) insertar(c, """
                        INSERT INTO movimiento (bien_id, tipo, fecha, ubicacion_origen_id, ubicacion_destino_id,
                                                persona_origen_id, persona_destino_id, motivo, referencia,
                                                usuario_id, creado_en)
                        VALUES (?,?,?,?,?,?,?,?,?,?,?)
                        """, bienId, tipo, fecha, origen, destino, personaOrigen, personaDestino, motivo,
                referencia, usuarioId, Fechas.texto(LocalDateTime.now()));
    }

    public long contar() {
        return contar("SELECT COUNT(*) FROM movimiento");
    }

    public List<Object[]> resumenPorTipo(LocalDate desde, LocalDate hasta) {
        return consultar("""
                SELECT tipo, COUNT(*) FROM movimiento WHERE fecha BETWEEN ? AND ?
                GROUP BY tipo ORDER BY COUNT(*) DESC
                """, rs -> new Object[]{rs.getString(1), rs.getLong(2)}, desde, hasta);
    }
}
