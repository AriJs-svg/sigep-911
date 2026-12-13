package com.ven911.sigep.domain;

public enum Titularidad {
    PROPIO("Propio"),
    NACIONAL("Nacional"),
    ADSCRITO("Adscrito"),
    COMODATO("En comodato"),
    OTRO("Otro");

    private final String etiqueta;

    Titularidad(String etiqueta) {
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
