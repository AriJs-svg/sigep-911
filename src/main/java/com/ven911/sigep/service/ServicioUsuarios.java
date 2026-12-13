package com.ven911.sigep.service;

import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.domain.Usuario;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.UsuarioRepositorio;
import com.ven911.sigep.security.PasswordHasher;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.util.Validadores;

import java.util.List;

public final class ServicioUsuarios extends ServicioBase {

    public static final String USUARIO_INICIAL = "admin";
    public static final String CLAVE_INICIAL = "Admin911*";

    private final UsuarioRepositorio usuarios;
    private final PasswordHasher hasher;

    public ServicioUsuarios(UsuarioRepositorio usuarios, PasswordHasher hasher, ServicioAuditoria auditoria) {
        super(auditoria);
        this.usuarios = usuarios;
        this.hasher = hasher;
    }

    /** Crea el administrador inicial en una base nueva. Debe cambiar la clave al entrar. */
    public boolean asegurarAdministradorInicial() {
        if (!usuarios.listar().isEmpty()) {
            return false;
        }
        PasswordHasher.Hash hash = hasher.hashear(CLAVE_INICIAL);
        int id = usuarios.insertar(USUARIO_INICIAL, "Administrador del Sistema", Rol.ADMINISTRADOR,
                hash.hash(), hash.salt(), true, true);
        auditoria.registrarSistema("INICIALIZACION", "usuario", id,
                "Administrador inicial creado; debe cambiar la contrasena en el primer acceso");
        return true;
    }

    public List<Usuario> listar() {
        exigir(Permiso.USUARIOS_ADMINISTRAR);
        return usuarios.listar();
    }

    public int crear(String nombreUsuario, String nombreCompleto, Rol rol, String password, String confirmacion) {
        exigir(Permiso.USUARIOS_ADMINISTRAR);
        String login = Validadores.usuario(nombreUsuario);
        String nombre = Validadores.requerido(nombreCompleto, "nombre completo");
        if (rol == null) {
            throw new ValidacionException("rol", "Debe seleccionar un rol");
        }
        if (password == null || !password.equals(confirmacion)) {
            throw new ValidacionException("confirmacion", "La confirmacion no coincide con la contrasena");
        }
        PasswordHasher.validarFortaleza(password);
        if (usuarios.existeUsuario(login, null)) {
            throw new ValidacionException("usuario", "Ya existe un usuario con ese identificador");
        }
        PasswordHasher.Hash hash = hasher.hashear(password);
        int id = usuarios.insertar(login, nombre, rol, hash.hash(), hash.salt(), true, true);
        auditar("CREAR_USUARIO", "usuario", id, "Usuario " + login + " con rol " + rol.name());
        return id;
    }

    /** Alta desde la pantalla de acceso; no exige sesión ni cambio obligatorio de clave. */
    public int registrarDesdeLogin(String nombreUsuario, String nombreCompleto, Rol rol,
                                   String password, String confirmacion) {
        String login = Validadores.usuario(nombreUsuario);
        String nombre = Validadores.requerido(nombreCompleto, "nombre completo");
        if (rol == null) {
            throw new ValidacionException("rol", "Debe seleccionar un rol");
        }
        if (password == null || !password.equals(confirmacion)) {
            throw new ValidacionException("confirmacion", "La confirmación no coincide con la contraseña");
        }
        PasswordHasher.validarFortaleza(password);
        if (usuarios.existeUsuario(login, null)) {
            throw new ValidacionException("usuario", "Ya existe un usuario con ese identificador");
        }
        PasswordHasher.Hash hash = hasher.hashear(password);
        int id = usuarios.insertar(login, nombre, rol, hash.hash(), hash.salt(), false, true);
        auditoria.registrarSistema("REGISTRO_USUARIO", "usuario", id,
                "Usuario " + login + " registrado desde el inicio de sesión con rol " + rol.name()
                        + "; cambio obligatorio desactivado");
        return id;
    }

    public void actualizar(int id, String nombreCompleto, Rol rol, boolean activo) {
        exigir(Permiso.USUARIOS_ADMINISTRAR);
        Usuario actual = usuarios.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el usuario indicado"));
        String nombre = Validadores.requerido(nombreCompleto, "nombre completo");
        if (rol == null) {
            throw new ValidacionException("rol", "Debe seleccionar un rol");
        }
        Usuario enSesion = SesionActual.actual().usuario();
        if (id == enSesion.id() && !activo) {
            throw new ValidacionException("No puede desactivar su propio usuario");
        }
        if (actual.rol() == Rol.ADMINISTRADOR && (!activo || rol != Rol.ADMINISTRADOR)
                && usuarios.contarAdministradoresActivos() <= 1) {
            throw new ValidacionException("Debe existir al menos un administrador activo");
        }
        usuarios.actualizar(id, nombre, rol, activo);
        auditar("ACTUALIZAR_USUARIO", "usuario", id,
                "Usuario " + actual.usuario() + " rol " + rol.name() + " activo=" + activo);
    }

    public void restablecerPassword(int id, String nueva, String confirmacion) {
        exigir(Permiso.USUARIOS_ADMINISTRAR);
        Usuario actual = usuarios.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el usuario indicado"));
        if (nueva == null || !nueva.equals(confirmacion)) {
            throw new ValidacionException("confirmacion", "La confirmacion no coincide con la contrasena");
        }
        PasswordHasher.validarFortaleza(nueva);
        PasswordHasher.Hash hash = hasher.hashear(nueva);
        usuarios.actualizarPassword(id, hash.hash(), hash.salt(), true);
        auditar("RESTABLECER_PASSWORD", "usuario", id,
                "Contrasena restablecida para " + actual.usuario() + "; cambio obligatorio al ingresar");
    }

    public void desactivar(int id) {
        exigir(Permiso.USUARIOS_ADMINISTRAR);
        Usuario actual = usuarios.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el usuario indicado"));
        if (id == SesionActual.actual().usuario().id()) {
            throw new ValidacionException("No puede desactivar su propio usuario");
        }
        if (actual.rol() == Rol.ADMINISTRADOR && usuarios.contarAdministradoresActivos() <= 1) {
            throw new ValidacionException("Debe existir al menos un administrador activo");
        }
        usuarios.eliminarLogico(id);
        auditar("DESACTIVAR_USUARIO", "usuario", id, "Usuario " + actual.usuario() + " desactivado");
    }

    public long contarAdministradoresActivos() {
        return usuarios.contarAdministradoresActivos();
    }
}
