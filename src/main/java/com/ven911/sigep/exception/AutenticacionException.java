package com.ven911.sigep.exception;

/** Error de autenticacion o de sesion. */
public class AutenticacionException extends RuntimeException {

    public AutenticacionException(String mensaje) {
        super(mensaje);
    }
}
