package com.ven911.sigep.domain;

public enum TipoDocumento {
    FOTO("Fotografia"),
    ACTA("Acta"),
    FACTURA("Factura"),
    CERTIFICADO("Certificado"),
    INFORME("Informe"),
    SOLICITUD("Solicitud"),
    OTRO("Otro");

    private final String etiqueta;

    TipoDocumento(String etiqueta) {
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
