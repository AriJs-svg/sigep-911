package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.CredencialUsuario;
import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.domain.Usuario;
import com.ven911.sigep.util.Fechas;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class UsuarioRepositorio extends RepositorioBase {

    private static final String COLUMNAS = """
            SELECT id, usuario, nombre_completo, rol, activo, debe_cambiar_password, ultimo_acceso
            FROM usuario
            """;

    public UsuarioRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("usuario"),
                rs.getString("nombre_completo"),
                Rol.valueOf(rs.getString("rol")),
                rs.getInt("activo") == 1,
                rs.getInt("debe_cambiar_password") == 1,
                rs.getString("ultimo_acceso"));
    }

    public Optional<Usuario> buscarPorUsuario(String usuario) {
        return consultarUno(COLUMNAS + " WHERE usuario = ?", UsuarioRepositorio::mapear, usuario);
    }

    public Optional<Usuario> buscarPorId(int id) {
        return consultarUno(COLUMNAS + " WHERE id = ?", UsuarioRepositorio::mapear, id);
    }

    public List<Usuario> listar() {
        return consultar(COLUMNAS + " ORDER BY nombre_completo", UsuarioRepositorio::mapear);
    }

    public Optional<CredencialUsuario> credencial(int usuarioId) {
        return consultarUno(
                "SELECT id, password_hash, password_salt FROM usuario WHERE id = ?",
                rs -> new CredencialUsuario(rs.getInt("id"), rs.getString("password_hash"),
                        rs.getString("password_salt")),
                usuarioId);
    }

    public String bloqueadoHasta(int usuarioId) {
        return consultarUno("SELECT bloqueado_hasta FROM usuario WHERE id = ?",
                rs -> rs.getString("bloqueado_hasta"), usuarioId).orElse(null);
    }

    public int intentosFallidos(int usuarioId) {
        return (int) contar("SELECT COALESCE(intentos_fallidos,0) FROM usuario WHERE id = ?", usuarioId);
    }

    public int insertar(String usuario, String nombreCompleto, Rol rol, String hash, String salt,
                        boolean debeCambiar, boolean activo) {
        return (int) insertar("""
                        INSERT INTO usuario (usuario, nombre_completo, rol, password_hash, password_salt,
                                             debe_cambiar_password, activo, creado_en)
                        VALUES (?,?,?,?,?,?,?,?)
                        """,
                usuario, nombreCompleto, rol, hash, salt, debeCambiar, activo, Fechas.texto(LocalDateTime.now()));
    }

    public void actualizar(int id, String nombreCompleto, Rol rol, boolean activo) {
        ejecutar("""
                UPDATE usuario SET nombre_completo = ?, rol = ?, activo = ?, actualizado_en = ?
                WHERE id = ?
                """, nombreCompleto, rol, activo, Fechas.texto(LocalDateTime.now()), id);
    }

    public void actualizarPassword(int id, String hash, String salt, boolean debeCambiar) {
        ejecutar("""
                UPDATE usuario SET password_hash = ?, password_salt = ?, debe_cambiar_password = ?,
                       intentos_fallidos = 0, bloqueado_hasta = NULL, actualizado_en = ?
                WHERE id = ?
                """, hash, salt, debeCambiar, Fechas.texto(LocalDateTime.now()), id);
    }

    public void registrarIntentoFallido(int id, int intentos, LocalDateTime bloqueadoHasta) {
        ejecutar("UPDATE usuario SET intentos_fallidos = ?, bloqueado_hasta = ? WHERE id = ?",
                intentos, Fechas.texto(bloqueadoHasta), id);
    }

    public void registrarAcceso(int id) {
        ejecutar("UPDATE usuario SET intentos_fallidos = 0, bloqueado_hasta = NULL, ultimo_acceso = ? WHERE id = ?",
                Fechas.texto(LocalDateTime.now()), id);
    }

    public long contarAdministradoresActivos() {
        return contar("SELECT COUNT(*) FROM usuario WHERE rol = 'ADMINISTRADOR' AND activo = 1");
    }

    public boolean existeUsuario(String usuario, Integer excluirId) {
        return consultarUno("SELECT id FROM usuario WHERE usuario = ? AND id <> ?",
                rs -> rs.getInt(1), usuario, excluirId == null ? -1 : excluirId).isPresent();
    }

    public void eliminarLogico(int id) {
        ejecutar("UPDATE usuario SET activo = 0, actualizado_en = ? WHERE id = ?",
                Fechas.texto(LocalDateTime.now()), id);
    }

    public void insertar(Connection c, String usuario, String nombreCompleto, Rol rol, String hash,
                         String salt, boolean debeCambiar, boolean activo) throws SQLException {
        insertar(c, """
                        INSERT INTO usuario (usuario, nombre_completo, rol, password_hash, password_salt,
                                             debe_cambiar_password, activo, creado_en)
                        VALUES (?,?,?,?,?,?,?,?)
                        """,
                usuario, nombreCompleto, rol, hash, salt, debeCambiar, activo,
                Fechas.texto(LocalDateTime.now()));
    }
}
