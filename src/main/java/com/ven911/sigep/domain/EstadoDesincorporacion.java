package com.ven911.sigep.domain;

public enum EstadoDesincorporacion {
    SOLICITADA("Solicitada"),
    EN_REVISION("En revision"),
    APROBADA("Aprobada"),
    RECHAZADA("Rechazada"),
    EJECUTADA("Ejecutada");

    private final String etiqueta;

    EstadoDesincorporacion(String etiqueta) {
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
