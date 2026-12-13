package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.domain.Desincorporacion;
import com.ven911.sigep.domain.EstadoDesincorporacion;
import com.ven911.sigep.domain.MotivoDesincorporacion;
import com.ven911.sigep.util.Fechas;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class DesincorporacionRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT d.id, d.bien_id, b.codigo_patrimonial, b.nombre AS bien_nombre, d.expediente_id,
                   e.codigo AS expediente_codigo, d.motivo, d.descripcion, d.fecha_solicitud, d.estado,
                   d.dictamen, au.nombre_completo AS autorizado_por, d.fecha_autorizacion,
                   us.nombre_completo AS solicitante, d.creado_en
            FROM desincorporacion d
            JOIN bien b ON b.id = d.bien_id
            LEFT JOIN expediente e ON e.id = d.expediente_id
            LEFT JOIN usuario au ON au.id = d.autorizado_por
            JOIN usuario us ON us.id = d.usuario_id
            """;

    public DesincorporacionRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Desincorporacion mapear(ResultSet rs) throws SQLException {
        return new Desincorporacion(rs.getInt("id"), rs.getInt("bien_id"), rs.getString("codigo_patrimonial"),
                rs.getString("bien_nombre"), enteroNulo(rs, "expediente_id"), rs.getString("expediente_codigo"),
                MotivoDesincorporacion.valueOf(rs.getString("motivo")), rs.getString("descripcion"),
                fecha(rs, "fecha_solicitud"), EstadoDesincorporacion.valueOf(rs.getString("estado")),
                rs.getString("dictamen"), rs.getString("autorizado_por"), fechaHora(rs, "fecha_autorizacion"),
                rs.getString("solicitante"), fechaHora(rs, "creado_en"));
    }

    public List<Desincorporacion> listar(EstadoDesincorporacion estado, String texto) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (estado != null) {
            sql.append(" AND d.estado = ?");
            p.add(estado);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (b.codigo_patrimonial LIKE ? OR b.nombre LIKE ? OR d.descripcion LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            for (int i = 0; i < 3; i++) {
                p.add(patron);
            }
        }
        sql.append(" ORDER BY d.fecha_solicitud DESC, d.id DESC");
        return consultar(sql.toString(), DesincorporacionRepositorio::mapear, p.toArray());
    }

    public List<Desincorporacion> porBien(int bienId) {
        return consultar(SELECT + " WHERE d.bien_id = ? ORDER BY d.id DESC",
                DesincorporacionRepositorio::mapear, bienId);
    }

    public Optional<Desincorporacion> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE d.id = ?", DesincorporacionRepositorio::mapear, id);
    }

    public Optional<Desincorporacion> abiertaPorBien(int bienId) {
        return consultarUno(SELECT + " WHERE d.bien_id = ? AND d.estado IN ('SOLICITADA','EN_REVISION','APROBADA')"
                + " ORDER BY d.id DESC LIMIT 1", DesincorporacionRepositorio::mapear, bienId);
    }

    public int insertar(int bienId, Integer expedienteId, MotivoDesincorporacion motivo, String descripcion,
                        LocalDate solicitud, int usuarioId) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, bienId, expedienteId, motivo, descripcion, solicitud, usuarioId);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la solicitud de desincorporacion", e);
        }
    }

    public int insertar(Connection c, int bienId, Integer expedienteId, MotivoDesincorporacion motivo,
                        String descripcion, LocalDate solicitud, int usuarioId) throws SQLException {
        return (int) insertar(c, """
                        INSERT INTO desincorporacion (bien_id, expediente_id, motivo, descripcion, fecha_solicitud,
                                                      estado, usuario_id, creado_en)
                        VALUES (?,?,?,?,?, 'SOLICITADA', ?,?)
                        """, bienId, expedienteId, motivo, descripcion, solicitud, usuarioId,
                Fechas.texto(LocalDateTime.now()));
    }

    public void cambiarEstado(int id, EstadoDesincorporacion estado, String dictamen, Integer autorizadoPor,
                              LocalDateTime fechaAutorizacion) {
        try (Connection c = baseDatos.abrir()) {
            cambiarEstado(c, id, estado, dictamen, autorizadoPor, fechaAutorizacion);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la desincorporacion", e);
        }
    }

    public void cambiarEstado(Connection c, int id, EstadoDesincorporacion estado, String dictamen,
                              Integer autorizadoPor, LocalDateTime fechaAutorizacion) throws SQLException {
        ejecutar(c, "UPDATE desincorporacion SET estado = ?, dictamen = COALESCE(?, dictamen),"
                + " autorizado_por = COALESCE(?, autorizado_por), fecha_autorizacion = COALESCE(?, fecha_autorizacion)"
                + " WHERE id = ?", estado, dictamen, autorizadoPor, Fechas.texto(fechaAutorizacion), id);
    }

    public long contarPendientes() {
        return contar("SELECT COUNT(*) FROM desincorporacion WHERE estado IN ('SOLICITADA','EN_REVISION')");
    }

    public long contarPorEstado(EstadoDesincorporacion estado) {
        return contar("SELECT COUNT(*) FROM desincorporacion WHERE estado = ?", estado);
    }
}
