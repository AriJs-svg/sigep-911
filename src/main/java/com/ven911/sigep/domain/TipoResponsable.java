package com.ven911.sigep.domain;

public enum TipoResponsable {
    USO("Responsable de uso"),
    ADMINISTRATIVO("Responsable administrativo"),
    PATRIMONIAL("Responsable patrimonial"),
    MIXTO("Varias responsabilidades");

    private final String etiqueta;

    TipoResponsable(String etiqueta) {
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
