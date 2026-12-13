package com.ven911.sigep.security;

import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.domain.Usuario;
import com.ven911.sigep.exception.AutenticacionException;
import com.ven911.sigep.exception.PermisoDenegadoException;

import java.time.LocalDateTime;

/** Sesion activa del usuario autenticado. */
public record Sesion(Usuario usuario, LocalDateTime inicio) {

    public Rol rol() {
        return usuario.rol();
    }

    public boolean puede(Permiso permiso) {
        return PoliticaRoles.permite(rol(), permiso);
    }

    public void exigir(Permiso permiso) {
        if (!puede(permiso)) {
            throw new PermisoDenegadoException(
                    "El rol " + rol().etiqueta() + " no tiene el permiso: " + permiso.descripcion());
        }
    }

    public static Sesion iniciar(Usuario usuario) {
        return new Sesion(usuario, LocalDateTime.now());
    }

    public static Sesion requerida() {
        Sesion sesion = SesionActual.actual();
        if (sesion == null) {
            throw new AutenticacionException("No hay una sesion activa");
        }
        return sesion;
    }
}
