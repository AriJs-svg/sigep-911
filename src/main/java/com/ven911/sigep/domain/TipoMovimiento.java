package com.ven911.sigep.domain;

public enum TipoMovimiento {
    TRASLADO("Traslado"),
    ASIGNACION("Asignacion"),
    DEVOLUCION("Devolucion"),
    MANTENIMIENTO("Mantenimiento"),
    INSPECCION("Inspeccion"),
    PRESTAMO("Prestamo"),
    DEVOLUCION_PRESTAMO("Devolucion de prestamo"),
    DESINCORPORACION("Desincorporacion"),
    CAMBIO_CODIGO("Cambio de codigo"),
    OTRO("Otro");

    private final String etiqueta;

    TipoMovimiento(String etiqueta) {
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
