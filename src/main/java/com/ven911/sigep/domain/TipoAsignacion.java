package com.ven911.sigep.domain;

public enum TipoAsignacion {
    USO("Uso"),
    ADMINISTRATIVO("Administrativo"),
    PATRIMONIAL("Patrimonial");

    private final String etiqueta;

    TipoAsignacion(String etiqueta) {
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
