package com.ven911.sigep.security;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.CredencialUsuario;
import com.ven911.sigep.domain.Usuario;
import com.ven911.sigep.exception.AutenticacionException;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.ConfiguracionRepositorio;
import com.ven911.sigep.repository.UsuarioRepositorio;
import com.ven911.sigep.service.ServicioAuditoria;
import com.ven911.sigep.util.Fechas;
import com.ven911.sigep.util.Validadores;

import java.time.LocalDateTime;
import java.util.Optional;

/** Autenticacion, bloqueo por intentos fallidos y cambio de contrasena. */
public final class ServicioAutenticacion {

    private final UsuarioRepositorio usuarios;
    private final ConfiguracionRepositorio configuracion;
    private final PasswordHasher hasher;
    private final ServicioAuditoria auditoria;
    private final BaseDatos baseDatos;

    public ServicioAutenticacion(UsuarioRepositorio usuarios, ConfiguracionRepositorio configuracion,
                                 PasswordHasher hasher, ServicioAuditoria auditoria, BaseDatos baseDatos) {
        this.usuarios = usuarios;
        this.configuracion = configuracion;
        this.hasher = hasher;
        this.auditoria = auditoria;
        this.baseDatos = baseDatos;
    }

    public Sesion iniciarSesion(String nombreUsuario, String password) {
        String identificador = Validadores.usuario(nombreUsuario);
        if (password == null || password.isEmpty()) {
            throw new AutenticacionException("Debe indicar la contrasena");
        }
        int maxIntentos = configuracion.entero("seguridad.max_intentos", 5);
        int minutosBloqueo = configuracion.entero("seguridad.minutos_bloqueo", 15);

        Optional<Usuario> encontrado = usuarios.buscarPorUsuario(identificador);
        if (encontrado.isEmpty()) {
            hasher.verificarSenuelo(password);
            auditoria.registrarSistema("LOGIN_FALLIDO", "usuario", null,
                    "Identificador inexistente: " + identificador);
            throw new AutenticacionException("Usuario o contrasena incorrectos");
        }
        Usuario usuario = encontrado.get();
        LocalDateTime bloqueadoHasta = Fechas.aFechaHora(usuarios.bloqueadoHasta(usuario.id()));
        if (bloqueadoHasta != null && bloqueadoHasta.isAfter(LocalDateTime.now())) {
            throw new AutenticacionException(
                    "Cuenta bloqueada temporalmente. Intente nuevamente despues de "
                            + Fechas.visual(bloqueadoHasta));
        }
        if (!usuario.activo()) {
            throw new AutenticacionException("El usuario esta inactivo. Contacte al administrador");
        }
        CredencialUsuario credencial = usuarios.credencial(usuario.id())
                .orElseThrow(() -> new AutenticacionException("Credencial no disponible"));
        if (!hasher.verificar(password, credencial.hash(), credencial.salt())) {
            int intentos = usuarios.intentosFallidos(usuario.id()) + 1;
            LocalDateTime bloqueo = intentos >= maxIntentos ? LocalDateTime.now().plusMinutes(minutosBloqueo) : null;
            usuarios.registrarIntentoFallido(usuario.id(), intentos, bloqueo);
            auditoria.registrarConUsuario(usuario, "LOGIN_FALLIDO", "usuario", usuario.id(),
                    "Intento " + intentos + " de " + maxIntentos);
            throw new AutenticacionException("Usuario o contrasena incorrectos");
        }
        usuarios.registrarAcceso(usuario.id());
        Usuario actualizado = usuarios.buscarPorId(usuario.id()).orElse(usuario);
        Sesion sesion = Sesion.iniciar(actualizado);
        SesionActual.iniciar(sesion);
        auditoria.registrarConUsuario(actualizado, "INICIO_SESION", "usuario", actualizado.id(),
                "Rol " + actualizado.rol().name());
        return sesion;
    }

    public void cerrarSesion() {
        if (SesionActual.haySesion()) {
            auditoria.registrar("CIERRE_SESION", "usuario", usuarioActual().id(), "Sesion finalizada");
        }
        SesionActual.cerrar();
    }

    public void cambiarPassword(String actual, String nueva, String confirmacion) {
        Sesion sesion = Sesion.requerida();
        Usuario usuario = sesion.usuario();
        CredencialUsuario credencial = usuarios.credencial(usuario.id())
                .orElseThrow(() -> new AutenticacionException("Credencial no disponible"));
        if (!hasher.verificar(actual, credencial.hash(), credencial.salt())) {
            throw new AutenticacionException("La contrasena actual no es correcta");
        }
        if (nueva == null || !nueva.equals(confirmacion)) {
            throw new ValidacionException("La confirmacion no coincide con la nueva contrasena");
        }
        PasswordHasher.validarFortaleza(nueva);
        if (hasher.verificar(nueva, credencial.hash(), credencial.salt())) {
            throw new ValidacionException("La nueva contrasena debe ser diferente a la actual");
        }
        PasswordHasher.Hash hash = hasher.hashear(nueva);
        baseDatos.enTransaccion(c -> {
            usuarios.actualizarPassword(usuario.id(), hash.hash(), hash.salt(), false);
            return null;
        });
        auditoria.registrar("CAMBIO_PASSWORD", "usuario", usuario.id(), "Contrasena actualizada por el usuario");
    }

    private Usuario usuarioActual() {
        return SesionActual.actual().usuario();
    }
}
