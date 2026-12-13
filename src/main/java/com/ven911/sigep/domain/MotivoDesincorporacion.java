package com.ven911.sigep.domain;

public enum MotivoDesincorporacion {
    OBSOLESCENCIA("Obsolescencia"),
    DETERIORO("Deterioro"),
    PERDIDA("Perdida"),
    ROBO("Robo"),
    DONACION("Donacion"),
    TRANSFERENCIA("Transferencia"),
    OTRO("Otro");

    private final String etiqueta;

    MotivoDesincorporacion(String etiqueta) {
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
