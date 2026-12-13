package com.ven911.sigep.domain;

public enum EstadoBien {
    ACTIVO("Activo"),
    ASIGNADO("Asignado"),
    EN_MANTENIMIENTO("En mantenimiento"),
    PENDIENTE_INSPECCION("Pendiente de inspeccion"),
    EN_PRESTAMO("En prestamo"),
    DESINCORPORADO("Desincorporado"),
    EXTRAVIADO("Extraviado");

    private final String etiqueta;

    EstadoBien(String etiqueta) {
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
