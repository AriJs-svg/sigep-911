package com.ven911.sigep.domain;

public enum CondicionFisica {
    BUENO("Bueno"),
    REGULAR("Regular"),
    MALO("Malo"),
    INOPERATIVO("Inoperativo");

    private final String etiqueta;

    CondicionFisica(String etiqueta) {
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
