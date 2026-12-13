package com.ven911.sigep.reports;

public enum FormatoReporte {
    PDF("PDF"),
    EXCEL("Excel (XLSX)");

    private final String etiqueta;

    FormatoReporte(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    public String extension() {
        return this == PDF ? "pdf" : "xlsx";
    }
}
