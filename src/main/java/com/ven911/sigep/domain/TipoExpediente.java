package com.ven911.sigep.domain;

public enum TipoExpediente {
    INCORPORACION("Incorporacion"),
    ASIGNACION("Asignacion"),
    MOVIMIENTO("Movimiento"),
    MANTENIMIENTO("Mantenimiento"),
    INSPECCION("Inspeccion"),
    PRESTAMO("Prestamo"),
    DESINCORPORACION("Desincorporacion"),
    GENERAL("General");

    private final String etiqueta;

    TipoExpediente(String etiqueta) {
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
