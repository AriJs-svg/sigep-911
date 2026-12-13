package com.ven911.sigep.domain;

public enum ResultadoInspeccion {
    CONFORME("Conforme"),
    CON_OBSERVACIONES("Con observaciones"),
    NO_CONFORME("No conforme");

    private final String etiqueta;

    ResultadoInspeccion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
