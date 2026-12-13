package com.ven911.sigep.domain;

public enum EstadoExpediente {
    ABIERTO("Abierto"),
    EN_REVISION("En revision"),
    CERRADO("Cerrado"),
    ARCHIVADO("Archivado");

    private final String etiqueta;

    EstadoExpediente(String etiqueta) {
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
