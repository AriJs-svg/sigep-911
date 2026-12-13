package com.ven911.sigep.exception;

/** Error de validacion de datos de entrada. */
public class ValidacionException extends RuntimeException {

    private final String campo;

    public ValidacionException(String mensaje) {
        this(null, mensaje);
    }

    public ValidacionException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String campo() {
        return campo;
    }
}
