package com.ven911.sigep.domain;

public enum FormaAdquisicion {
    COMPRA("Compra"),
    DONACION("Donacion"),
    TRANSFERENCIA("Transferencia"),
    COMODATO("Comodato"),
    ASIGNACION("Asignacion"),
    CONFISCACION("Confiscacion"),
    OTRA("Otra");

    private final String etiqueta;

    FormaAdquisicion(String etiqueta) {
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
