package com.ven911.sigep.domain;

public enum EstadoPrestamo {
    SOLICITADO("Solicitado"),
    VIGENTE("Vigente"),
    DEVUELTO("Devuelto"),
    VENCIDO("Vencido"),
    CANCELADO("Cancelado");

    private final String etiqueta;

    EstadoPrestamo(String etiqueta) {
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
