package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.domain.RegistroAuditoria;
import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.util.Fechas;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class AuditoriaRepositorio extends RepositorioBase {

    public AuditoriaRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static RegistroAuditoria mapear(ResultSet rs) throws SQLException {
        String rol = rs.getString("rol");
        return new RegistroAuditoria(rs.getLong("id"), rs.getString("usuario_nombre"),
                rol == null ? null : Rol.valueOf(rol), rs.getString("accion"), rs.getString("entidad"),
                enteroNulo(rs, "entidad_id"), rs.getString("detalle"), fechaHora(rs, "fecha"),
                rs.getString("equipo"));
    }

    public void registrar(Integer usuarioId, String usuarioNombre, Rol rol, String accion, String entidad,
                          Integer entidadId, String detalle, String equipo) {
        insertar("""
                        INSERT INTO auditoria (usuario_id, usuario_nombre, rol, accion, entidad, entidad_id,
                                               detalle, fecha, equipo)
                        VALUES (?,?,?,?,?,?,?,?,?)
                        """, usuarioId, usuarioNombre, rol, accion, entidad, entidadId, detalle,
                Fechas.texto(LocalDateTime.now()), equipo);
    }

    public void registrar(Connection c, Integer usuarioId, String usuarioNombre, Rol rol, String accion,
                          String entidad, Integer entidadId, String detalle, String equipo) throws SQLException {
        insertar(c, """
                        INSERT INTO auditoria (usuario_id, usuario_nombre, rol, accion, entidad, entidad_id,
                                               detalle, fecha, equipo)
                        VALUES (?,?,?,?,?,?,?,?,?)
                        """, usuarioId, usuarioNombre, rol, accion, entidad, entidadId, detalle,
                Fechas.texto(LocalDateTime.now()), equipo);
    }

    public List<RegistroAuditoria> listar(String texto, String entidad, LocalDateTime desde, int limite) {
        StringBuilder sql = new StringBuilder("SELECT * FROM auditoria WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (usuario_nombre LIKE ? OR accion LIKE ? OR detalle LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            for (int i = 0; i < 3; i++) {
                p.add(patron);
            }
        }
        if (entidad != null && !entidad.isBlank()) {
            sql.append(" AND entidad = ?");
            p.add(entidad);
        }
        if (desde != null) {
            sql.append(" AND fecha >= ?");
            p.add(Fechas.texto(desde));
        }
        sql.append(" ORDER BY fecha DESC, id DESC LIMIT ?");
        p.add(limite);
        return consultar(sql.toString(), AuditoriaRepositorio::mapear, p.toArray());
    }

    public List<String> entidades() {
        return consultar("SELECT DISTINCT entidad FROM auditoria ORDER BY entidad", rs -> rs.getString(1));
    }

    public long contar() {
        return contar("SELECT COUNT(*) FROM auditoria");
    }
}
