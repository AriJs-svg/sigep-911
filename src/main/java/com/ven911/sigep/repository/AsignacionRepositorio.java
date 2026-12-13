package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.domain.Asignacion;
import com.ven911.sigep.domain.EstadoAsignacion;
import com.ven911.sigep.domain.TipoAsignacion;
import com.ven911.sigep.util.Fechas;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class AsignacionRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT a.id, a.bien_id, b.codigo_patrimonial, b.nombre AS bien_nombre,
                   a.persona_id, TRIM(p.nombres || ' ' || p.apellidos) AS persona_nombre,
                   a.tipo, a.fecha_entrega, a.fecha_devolucion, a.acta_numero, a.estado,
                   a.observaciones, u.nombre_completo AS usuario, a.creado_en
            FROM asignacion a
            JOIN bien b ON b.id = a.bien_id
            JOIN persona p ON p.id = a.persona_id
            JOIN usuario u ON u.id = a.usuario_id
            """;

    public AsignacionRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Asignacion mapear(ResultSet rs) throws SQLException {
        return new Asignacion(rs.getInt("id"), rs.getInt("bien_id"), rs.getString("codigo_patrimonial"),
                rs.getString("bien_nombre"), rs.getInt("persona_id"), rs.getString("persona_nombre"),
                TipoAsignacion.valueOf(rs.getString("tipo")), fecha(rs, "fecha_entrega"),
                fecha(rs, "fecha_devolucion"), rs.getString("acta_numero"),
                EstadoAsignacion.valueOf(rs.getString("estado")), rs.getString("observaciones"),
                rs.getString("usuario"), fechaHora(rs, "creado_en"));
    }

    public List<Asignacion> listar(Integer bienId, EstadoAsignacion estado, String texto) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (bienId != null) {
            sql.append(" AND a.bien_id = ?");
            p.add(bienId);
        }
        if (estado != null) {
            sql.append(" AND a.estado = ?");
            p.add(estado);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (b.codigo_patrimonial LIKE ? OR b.nombre LIKE ? OR p.nombres LIKE ? OR p.apellidos LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            for (int i = 0; i < 4; i++) {
                p.add(patron);
            }
        }
        sql.append(" ORDER BY a.fecha_entrega DESC, a.id DESC");
        return consultar(sql.toString(), AsignacionRepositorio::mapear, p.toArray());
    }

    public List<Asignacion> porBien(int bienId) {
        return consultar(SELECT + " WHERE a.bien_id = ? ORDER BY a.fecha_entrega DESC, a.id DESC",
                AsignacionRepositorio::mapear, bienId);
    }

    public Optional<Asignacion> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE a.id = ?", AsignacionRepositorio::mapear, id);
    }

    public Optional<Asignacion> vigentePorBien(int bienId, TipoAsignacion tipo) {
        return consultarUno(SELECT + " WHERE a.bien_id = ? AND a.tipo = ? AND a.estado = 'VIGENTE'"
                        + " ORDER BY a.fecha_entrega DESC LIMIT 1",
                AsignacionRepositorio::mapear, bienId, tipo);
    }

    public int insertar(int bienId, int personaId, TipoAsignacion tipo, LocalDate entrega, String acta,
                        String observaciones, int usuarioId) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, bienId, personaId, tipo, entrega, acta, observaciones, usuarioId);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la asignacion", e);
        }
    }

    public int insertar(Connection c, int bienId, int personaId, TipoAsignacion tipo, LocalDate entrega,
                        String acta, String observaciones, int usuarioId) throws SQLException {
        return (int) insertar(c, """
                        INSERT INTO asignacion (bien_id, persona_id, tipo, fecha_entrega, acta_numero, estado,
                                                observaciones, usuario_id, creado_en)
                        VALUES (?,?,?,?,?, 'VIGENTE', ?,?,?)
                        """, bienId, personaId, tipo, entrega, acta, observaciones, usuarioId,
                Fechas.texto(LocalDateTime.now()));
    }

    public void cerrar(int id, LocalDate devolucion, EstadoAsignacion estado, String observaciones) {
        try (Connection c = baseDatos.abrir()) {
            cerrar(c, id, devolucion, estado, observaciones);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cerrar la asignacion", e);
        }
    }

    public void cerrar(Connection c, int id, LocalDate devolucion, EstadoAsignacion estado, String observaciones)
            throws SQLException {
        ejecutar(c, "UPDATE asignacion SET fecha_devolucion = ?, estado = ?,"
                + " observaciones = COALESCE(?, observaciones) WHERE id = ?", devolucion, estado, observaciones, id);
    }

    public void aprobar(Connection c, int id, String acta) throws SQLException {
        ejecutar(c, "UPDATE asignacion SET estado = 'VIGENTE', acta_numero = COALESCE(?, acta_numero) WHERE id = ?",
                acta, id);
    }

    public void anular(Connection c, int id, String motivo) throws SQLException {
        ejecutar(c, "UPDATE asignacion SET estado = 'ANULADA', observaciones = COALESCE(?, observaciones)"
                + " WHERE id = ?", motivo, id);
    }

    public long contarVigentes() {
        return contar("SELECT COUNT(*) FROM asignacion WHERE estado = 'VIGENTE'");
    }

    public long contarPorBien(int bienId) {
        return contar("SELECT COUNT(*) FROM asignacion WHERE bien_id = ?", bienId);
    }

    public boolean hayVigente(int bienId) {
        return contar("SELECT COUNT(*) FROM asignacion WHERE bien_id = ? AND estado = 'VIGENTE'", bienId) > 0;
    }

    public boolean hayVigente(Connection c, int bienId, int excluirId) throws SQLException {
        return contar(c, "SELECT COUNT(*) FROM asignacion WHERE bien_id = ? AND estado = 'VIGENTE' AND id <> ?",
                bienId, excluirId) > 0;
    }

    public List<Asignacion> porPersona(int personaId) {
        return consultar(SELECT + " WHERE a.persona_id = ? ORDER BY a.fecha_entrega DESC",
                AsignacionRepositorio::mapear, personaId);
    }
}
