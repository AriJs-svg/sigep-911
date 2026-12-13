package com.ven911.sigep.domain;

public enum TipoPrestamo {
    PRESTAMO("Prestamo"),
    COMODATO("Comodato");

    private final String etiqueta;

    TipoPrestamo(String etiqueta) {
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
