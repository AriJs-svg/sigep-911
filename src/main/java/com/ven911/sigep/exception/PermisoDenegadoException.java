package com.ven911.sigep.exception;

/** Operacion rechazada por falta de permisos del rol activo. */
public class PermisoDenegadoException extends RuntimeException {

    public PermisoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
