package com.ven911.sigep.repository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Documento;
import com.ven911.sigep.domain.TipoDocumento;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.util.Fechas;

public final class DocumentoRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT d.id, d.bien_id, d.expediente_id, d.asignacion_id, d.nombre, d.tipo, d.ruta, d.mime,
                   d.tamano_bytes, d.descripcion, u.nombre_completo AS subido_por, d.subido_en
            FROM documento d JOIN usuario u ON u.id = d.subido_por
            """;

    public DocumentoRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Documento mapear(ResultSet rs) throws SQLException {
        return new Documento(rs.getInt("id"), enteroNulo(rs, "bien_id"), enteroNulo(rs, "expediente_id"),
                enteroNulo(rs, "asignacion_id"), rs.getString("nombre"), TipoDocumento.valueOf(rs.getString("tipo")),
                rs.getString("ruta"), rs.getString("mime"), rs.getLong("tamano_bytes"), rs.getString("descripcion"),
                rs.getString("subido_por"), fechaHora(rs, "subido_en"));
    }

    public List<Documento> porBien(int bienId) {
        return consultar(SELECT + " WHERE d.bien_id = ? ORDER BY d.subido_en DESC", DocumentoRepositorio::mapear, bienId);
    }

    public List<Documento> porExpediente(int expedienteId) {
        return consultar(SELECT + " WHERE d.expediente_id = ? ORDER BY d.subido_en DESC",
                DocumentoRepositorio::mapear, expedienteId);
    }

    public List<Documento> listar(String texto, TipoDocumento tipo) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> parametros = new ArrayList<>();
        if (tipo != null) {
            sql.append(" AND d.tipo = ?");
            parametros.add(tipo);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (d.nombre LIKE ? OR d.descripcion LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            parametros.add(patron);
            parametros.add(patron);
        }
        sql.append(" ORDER BY d.subido_en DESC");
        return consultar(sql.toString(), DocumentoRepositorio::mapear, parametros.toArray());
    }

    public Optional<Documento> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE d.id = ?", DocumentoRepositorio::mapear, id);
    }

    public int insertar(Integer bienId, Integer expedienteId, Integer asignacionId, String nombre,
                        TipoDocumento tipo, String ruta, String mime, long tamano, String descripcion,
                        int usuarioId) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, bienId, expedienteId, asignacionId, nombre, tipo, ruta, mime, tamano, descripcion,
                    usuarioId);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el documento", e);
        }
    }

    public int insertar(Connection c, Integer bienId, Integer expedienteId, Integer asignacionId, String nombre,
                        TipoDocumento tipo, String ruta, String mime, long tamano, String descripcion,
                        int usuarioId) throws SQLException {
        return (int) insertar(c, """
                        INSERT INTO documento (bien_id, expediente_id, asignacion_id, nombre, tipo, ruta, mime,
                                               tamano_bytes, descripcion, subido_por, subido_en)
                        VALUES (?,?,?,?,?,?,?,?,?,?,?)
                        """, bienId, expedienteId, asignacionId, nombre, tipo, ruta, mime, tamano, descripcion,
                usuarioId, Fechas.texto(LocalDateTime.now()));
    }

    public void eliminar(int id) {
        ejecutar("DELETE FROM documento WHERE id = ?", id);
    }

    /**
     * Indica si el documento es un soporte que debe conservarse: pertenece a un expediente
     * de desincorporación, a un expediente cerrado o archivado, a un bien ya desincorporado
     * o a un bien con una desincorporación en trámite o ejecutada.
     */
    public boolean esSoporteProtegido(int id) {
        return contar("""
                SELECT COUNT(*)
                FROM documento d
                LEFT JOIN expediente e ON e.id = d.expediente_id
                LEFT JOIN bien b ON b.id = d.bien_id
                WHERE d.id = ?
                  AND (e.tipo = 'DESINCORPORACION'
                       OR e.estado IN ('CERRADO', 'ARCHIVADO')
                       OR b.estado = 'DESINCORPORADO'
                       OR EXISTS (SELECT 1
                                  FROM desincorporacion x
                                  WHERE x.estado <> 'RECHAZADA'
                                    AND (x.bien_id = d.bien_id OR x.expediente_id = d.expediente_id)))
                """, id) > 0;
    }
    public long contar() {
        return contar("SELECT COUNT(*) FROM documento");
    }
}
