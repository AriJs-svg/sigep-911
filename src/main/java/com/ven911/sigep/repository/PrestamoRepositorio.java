package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.domain.EstadoPrestamo;
import com.ven911.sigep.domain.Prestamo;
import com.ven911.sigep.domain.TipoPrestamo;
import com.ven911.sigep.util.Fechas;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PrestamoRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT pr.id, pr.bien_id, b.codigo_patrimonial, b.nombre AS bien_nombre, pr.persona_id,
                   TRIM(p.nombres || ' ' || p.apellidos) AS persona_nombre, pr.tipo, pr.fecha_inicio,
                   pr.fecha_fin_prevista, pr.fecha_devolucion, pr.estado, pr.condiciones, pr.observaciones,
                   u.nombre_completo AS usuario, pr.creado_en
            FROM prestamo pr
            JOIN bien b ON b.id = pr.bien_id
            JOIN persona p ON p.id = pr.persona_id
            JOIN usuario u ON u.id = pr.usuario_id
            """;

    public PrestamoRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Prestamo mapear(ResultSet rs) throws SQLException {
        return new Prestamo(rs.getInt("id"), rs.getInt("bien_id"), rs.getString("codigo_patrimonial"),
                rs.getString("bien_nombre"), rs.getInt("persona_id"), rs.getString("persona_nombre"),
                TipoPrestamo.valueOf(rs.getString("tipo")), fecha(rs, "fecha_inicio"),
                fecha(rs, "fecha_fin_prevista"), fecha(rs, "fecha_devolucion"),
                EstadoPrestamo.valueOf(rs.getString("estado")), rs.getString("condiciones"),
                rs.getString("observaciones"), rs.getString("usuario"), fechaHora(rs, "creado_en"));
    }

    public List<Prestamo> listar(Integer bienId, EstadoPrestamo estado, String texto) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (bienId != null) {
            sql.append(" AND pr.bien_id = ?");
            p.add(bienId);
        }
        if (estado != null) {
            sql.append(" AND pr.estado = ?");
            p.add(estado);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (b.codigo_patrimonial LIKE ? OR b.nombre LIKE ? OR p.nombres LIKE ? OR p.apellidos LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            for (int i = 0; i < 4; i++) {
                p.add(patron);
            }
        }
        sql.append(" ORDER BY pr.fecha_inicio DESC, pr.id DESC");
        return consultar(sql.toString(), PrestamoRepositorio::mapear, p.toArray());
    }

    public List<Prestamo> porBien(int bienId) {
        return consultar(SELECT + " WHERE pr.bien_id = ? ORDER BY pr.fecha_inicio DESC",
                PrestamoRepositorio::mapear, bienId);
    }

    public Optional<Prestamo> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE pr.id = ?", PrestamoRepositorio::mapear, id);
    }

    public Optional<Prestamo> vigentePorBien(int bienId) {
        return consultarUno(SELECT + " WHERE pr.bien_id = ? AND pr.estado = 'VIGENTE' ORDER BY pr.id DESC LIMIT 1",
                PrestamoRepositorio::mapear, bienId);
    }

    public int insertar(int bienId, int personaId, TipoPrestamo tipo, LocalDate inicio, LocalDate fin,
                        String condiciones, String observaciones, int usuarioId) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, bienId, personaId, tipo, inicio, fin, condiciones, observaciones, usuarioId);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el prestamo", e);
        }
    }

    public int insertar(Connection c, int bienId, int personaId, TipoPrestamo tipo, LocalDate inicio, LocalDate fin,
                        String condiciones, String observaciones, int usuarioId) throws SQLException {
        return (int) insertar(c, """
                        INSERT INTO prestamo (bien_id, persona_id, tipo, fecha_inicio, fecha_fin_prevista, estado,
                                              condiciones, observaciones, usuario_id, creado_en)
                        VALUES (?,?,?,?,?, 'VIGENTE', ?,?,?,?)
                        """, bienId, personaId, tipo, inicio, fin, condiciones, observaciones, usuarioId,
                Fechas.texto(LocalDateTime.now()));
    }

    public void devolver(int id, LocalDate devolucion, String observaciones) {
        try (Connection c = baseDatos.abrir()) {
            devolver(c, id, devolucion, observaciones);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la devolucion", e);
        }
    }

    public void devolver(Connection c, int id, LocalDate devolucion, String observaciones) throws SQLException {
        ejecutar(c, "UPDATE prestamo SET estado = 'DEVUELTO', fecha_devolucion = ?,"
                + " observaciones = COALESCE(?, observaciones) WHERE id = ?", devolucion, observaciones, id);
    }

    public void aprobar(Connection c, int id) throws SQLException {
        ejecutar(c, "UPDATE prestamo SET estado = 'VIGENTE' WHERE id = ?", id);
    }

    public void cancelar(int id, String motivo) {
        ejecutar("UPDATE prestamo SET estado = 'CANCELADO', observaciones = COALESCE(?, observaciones) WHERE id = ?",
                motivo, id);
    }

    public long contarVigentes() {
        return contar("SELECT COUNT(*) FROM prestamo WHERE estado = 'VIGENTE'");
    }

    public boolean hayVigente(int bienId) {
        return contar("SELECT COUNT(*) FROM prestamo WHERE bien_id = ? AND estado IN ('VIGENTE','SOLICITADO')",
                bienId) > 0;
    }

    public boolean hayVigente(Connection c, int bienId, int excluirId) throws SQLException {
        return contar(c, "SELECT COUNT(*) FROM prestamo WHERE bien_id = ? AND estado IN ('VIGENTE','SOLICITADO')"
                + " AND id <> ?", bienId, excluirId) > 0;
    }

    public boolean hayPrestado(int bienId) {
        return contar("SELECT COUNT(*) FROM prestamo WHERE bien_id = ? AND estado = 'VIGENTE'", bienId) > 0;
    }

    public boolean hayPrestado(Connection c, int bienId, int excluirId) throws SQLException {
        return contar(c, "SELECT COUNT(*) FROM prestamo WHERE bien_id = ? AND estado = 'VIGENTE' AND id <> ?",
                bienId, excluirId) > 0;
    }

    public long contarVencidos(LocalDate hoy) {
        return contar("SELECT COUNT(*) FROM prestamo WHERE estado = 'VIGENTE' AND fecha_fin_prevista < ?", hoy);
    }

    public List<Object[]> vencidos(LocalDate hoy) {
        return consultar("""
                SELECT b.codigo_patrimonial, b.nombre, TRIM(p.nombres || ' ' || p.apellidos), pr.fecha_fin_prevista
                FROM prestamo pr JOIN bien b ON b.id = pr.bien_id JOIN persona p ON p.id = pr.persona_id
                WHERE pr.estado = 'VIGENTE' AND pr.fecha_fin_prevista < ? ORDER BY pr.fecha_fin_prevista
                """, rs -> new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)}, hoy);
    }
}
