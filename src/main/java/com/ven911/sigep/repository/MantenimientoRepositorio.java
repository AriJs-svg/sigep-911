package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.domain.EstadoMantenimiento;
import com.ven911.sigep.domain.Mantenimiento;
import com.ven911.sigep.domain.TipoMantenimiento;
import com.ven911.sigep.util.Fechas;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class MantenimientoRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT m.id, m.bien_id, b.codigo_patrimonial, b.nombre AS bien_nombre, m.tipo, m.descripcion,
                   m.proveedor, m.costo, m.fecha_programada, m.fecha_ejecucion, m.estado, m.resultado,
                   u.nombre_completo AS usuario, m.creado_en
            FROM mantenimiento m
            JOIN bien b ON b.id = m.bien_id
            JOIN usuario u ON u.id = m.usuario_id
            """;

    public MantenimientoRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Mantenimiento mapear(ResultSet rs) throws SQLException {
        return new Mantenimiento(rs.getInt("id"), rs.getInt("bien_id"), rs.getString("codigo_patrimonial"),
                rs.getString("bien_nombre"), TipoMantenimiento.valueOf(rs.getString("tipo")),
                rs.getString("descripcion"), rs.getString("proveedor"), decimal(rs, "costo"),
                fecha(rs, "fecha_programada"), fecha(rs, "fecha_ejecucion"),
                EstadoMantenimiento.valueOf(rs.getString("estado")), rs.getString("resultado"),
                rs.getString("usuario"), fechaHora(rs, "creado_en"));
    }

    public List<Mantenimiento> listar(Integer bienId, EstadoMantenimiento estado, TipoMantenimiento tipo,
                                      String texto) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (bienId != null) {
            sql.append(" AND m.bien_id = ?");
            p.add(bienId);
        }
        if (estado != null) {
            sql.append(" AND m.estado = ?");
            p.add(estado);
        }
        if (tipo != null) {
            sql.append(" AND m.tipo = ?");
            p.add(tipo);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (b.codigo_patrimonial LIKE ? OR b.nombre LIKE ? OR m.descripcion LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            for (int i = 0; i < 3; i++) {
                p.add(patron);
            }
        }
        sql.append(" ORDER BY COALESCE(m.fecha_programada, m.fecha_ejecucion) DESC, m.id DESC");
        return consultar(sql.toString(), MantenimientoRepositorio::mapear, p.toArray());
    }

    public List<Mantenimiento> porBien(int bienId) {
        return consultar(SELECT + " WHERE m.bien_id = ? ORDER BY m.id DESC", MantenimientoRepositorio::mapear, bienId);
    }

    public Optional<Mantenimiento> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE m.id = ?", MantenimientoRepositorio::mapear, id);
    }

    public int insertar(int bienId, TipoMantenimiento tipo, String descripcion, String proveedor, BigDecimal costo,
                        LocalDate programada, EstadoMantenimiento estado, int usuarioId) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, bienId, tipo, descripcion, proveedor, costo, programada, estado, usuarioId);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el mantenimiento", e);
        }
    }

    public int insertar(Connection c, int bienId, TipoMantenimiento tipo, String descripcion, String proveedor,
                        BigDecimal costo, LocalDate programada, EstadoMantenimiento estado, int usuarioId)
            throws SQLException {
        return (int) insertar(c, """
                        INSERT INTO mantenimiento (bien_id, tipo, descripcion, proveedor, costo, fecha_programada,
                                                   estado, usuario_id, creado_en)
                        VALUES (?,?,?,?,?,?,?,?,?)
                        """, bienId, tipo, descripcion, proveedor, costo, programada, estado, usuarioId,
                Fechas.texto(LocalDateTime.now()));
    }

    public void finalizar(int id, LocalDate ejecucion, String resultado, BigDecimal costo) {
        try (Connection c = baseDatos.abrir()) {
            finalizar(c, id, ejecucion, resultado, costo);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo finalizar el mantenimiento", e);
        }
    }

    public void finalizar(Connection c, int id, LocalDate ejecucion, String resultado, BigDecimal costo)
            throws SQLException {
        ejecutar(c, "UPDATE mantenimiento SET estado = 'FINALIZADO', fecha_ejecucion = ?, resultado = ?, costo = ?"
                + " WHERE id = ?", ejecucion, resultado, costo, id);
    }

    public void cambiarEstado(int id, EstadoMantenimiento estado, String resultado) {
        ejecutar("UPDATE mantenimiento SET estado = ?, resultado = COALESCE(?, resultado) WHERE id = ?",
                estado, resultado, id);
    }

    public void cambiarEstado(Connection c, int id, EstadoMantenimiento estado, String resultado)
            throws SQLException {
        ejecutar(c, "UPDATE mantenimiento SET estado = ?, resultado = COALESCE(?, resultado) WHERE id = ?",
                estado, resultado, id);
    }

    public long contarPorEstado(EstadoMantenimiento estado) {
        return contar("SELECT COUNT(*) FROM mantenimiento WHERE estado = ?", estado);
    }

    public boolean hayActivo(int bienId) {
        return contar("SELECT COUNT(*) FROM mantenimiento WHERE bien_id = ? AND estado IN ('PROGRAMADO','EN_PROCESO')",
                bienId) > 0;
    }

    public boolean hayActivo(Connection c, int bienId, int excluirId) throws SQLException {
        return contar(c, "SELECT COUNT(*) FROM mantenimiento WHERE bien_id = ?"
                + " AND estado IN ('PROGRAMADO','EN_PROCESO') AND id <> ?", bienId, excluirId) > 0;
    }

    public Optional<Mantenimiento> activoPorBien(int bienId) {
        return consultarUno(SELECT + " WHERE m.bien_id = ? AND m.estado IN ('PROGRAMADO','EN_PROCESO')"
                + " ORDER BY m.id DESC LIMIT 1", MantenimientoRepositorio::mapear, bienId);
    }

    public long contarProgramadosEnRango(LocalDate desde, LocalDate hasta) {
        return contar("SELECT COUNT(*) FROM mantenimiento WHERE estado IN ('PROGRAMADO','EN_PROCESO')"
                + " AND fecha_programada BETWEEN ? AND ?", desde, hasta);
    }

    public List<Object[]> resumenPorTipo() {
        return consultar("SELECT tipo, COUNT(*), COALESCE(SUM(costo),0) FROM mantenimiento GROUP BY tipo",
                rs -> new Object[]{rs.getString(1), rs.getLong(2), rs.getDouble(3)});
    }
}
