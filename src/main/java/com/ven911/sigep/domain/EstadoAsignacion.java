package com.ven911.sigep.domain;

public enum EstadoAsignacion {
    PENDIENTE("Pendiente de autorizacion"),
    VIGENTE("Vigente"),
    DEVUELTA("Devuelta"),
    ANULADA("Anulada");

    private final String etiqueta;

    EstadoAsignacion(String etiqueta) {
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
