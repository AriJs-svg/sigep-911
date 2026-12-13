package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.domain.EstadoExpediente;
import com.ven911.sigep.domain.Expediente;
import com.ven911.sigep.domain.TipoExpediente;
import com.ven911.sigep.util.Fechas;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ExpedienteRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT e.id, e.codigo, e.bien_id, b.codigo_patrimonial AS bien_codigo, e.tipo, e.asunto,
                   e.descripcion, e.estado, e.fecha_apertura, e.fecha_cierre, u.nombre_completo AS usuario
            FROM expediente e
            LEFT JOIN bien b ON b.id = e.bien_id
            JOIN usuario u ON u.id = e.usuario_id
            """;

    public ExpedienteRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Expediente mapear(ResultSet rs) throws SQLException {
        return new Expediente(rs.getInt("id"), rs.getString("codigo"), enteroNulo(rs, "bien_id"),
                rs.getString("bien_codigo"), TipoExpediente.valueOf(rs.getString("tipo")), rs.getString("asunto"),
                rs.getString("descripcion"), EstadoExpediente.valueOf(rs.getString("estado")),
                fecha(rs, "fecha_apertura"), fecha(rs, "fecha_cierre"), rs.getString("usuario"));
    }

    public List<Expediente> listar(EstadoExpediente estado, TipoExpediente tipo, Integer bienId, String texto) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (estado != null) {
            sql.append(" AND e.estado = ?");
            p.add(estado);
        }
        if (tipo != null) {
            sql.append(" AND e.tipo = ?");
            p.add(tipo);
        }
        if (bienId != null) {
            sql.append(" AND e.bien_id = ?");
            p.add(bienId);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (e.codigo LIKE ? OR e.asunto LIKE ? OR b.codigo_patrimonial LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            for (int i = 0; i < 3; i++) {
                p.add(patron);
            }
        }
        sql.append(" ORDER BY e.fecha_apertura DESC, e.id DESC");
        return consultar(sql.toString(), ExpedienteRepositorio::mapear, p.toArray());
    }

    public Optional<Expediente> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE e.id = ?", ExpedienteRepositorio::mapear, id);
    }

    public Optional<Expediente> buscarPorCodigo(String codigo) {
        return consultarUno(SELECT + " WHERE e.codigo = ?", ExpedienteRepositorio::mapear, codigo);
    }

    public List<Expediente> porBien(int bienId) {
        return consultar(SELECT + " WHERE e.bien_id = ? ORDER BY e.fecha_apertura DESC",
                ExpedienteRepositorio::mapear, bienId);
    }

    public String siguienteCodigo(int anio) {
        String prefijo = "EXP-" + anio + "-";
        long cantidad = contar("SELECT COUNT(*) FROM expediente WHERE codigo LIKE ?", prefijo + "%");
        String codigo;
        do {
            cantidad++;
            codigo = prefijo + String.format("%04d", cantidad);
        } while (buscarPorCodigo(codigo).isPresent());
        return codigo;
    }

    public int insertar(String codigo, Integer bienId, TipoExpediente tipo, String asunto, String descripcion,
                        EstadoExpediente estado, LocalDate apertura, int usuarioId) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, codigo, bienId, tipo, asunto, descripcion, estado, apertura, usuarioId);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo abrir el expediente", e);
        }
    }

    public int insertar(Connection c, String codigo, Integer bienId, TipoExpediente tipo, String asunto,
                        String descripcion, EstadoExpediente estado, LocalDate apertura, int usuarioId)
            throws SQLException {
        return (int) insertar(c, """
                        INSERT INTO expediente (codigo, bien_id, tipo, asunto, descripcion, estado, fecha_apertura, usuario_id)
                        VALUES (?,?,?,?,?,?,?,?)
                        """, codigo, bienId, tipo, asunto, descripcion, estado, apertura, usuarioId);
    }

    public void actualizarEstado(int id, EstadoExpediente estado, LocalDate cierre, String descripcion) {
        try (Connection c = baseDatos.abrir()) {
            actualizarEstado(c, id, estado, cierre, descripcion);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el expediente", e);
        }
    }

    public void actualizarEstado(Connection c, int id, EstadoExpediente estado, LocalDate cierre, String descripcion)
            throws SQLException {
        ejecutar(c, "UPDATE expediente SET estado = ?, fecha_cierre = ?, descripcion = COALESCE(?, descripcion)"
                + " WHERE id = ?", estado, cierre, descripcion, id);
    }

    public long contarAbiertos() {
        return contar("SELECT COUNT(*) FROM expediente WHERE estado IN ('ABIERTO','EN_REVISION')");
    }
}
