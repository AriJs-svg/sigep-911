package com.ven911.sigep.util;

import java.text.Normalizer;
import java.util.Locale;

public final class Texto {

    private Texto() {
    }

    public static String limpiar(String valor) {
        return valor == null ? null : valor.trim().replaceAll("\\s+", " ");
    }

    public static String oVacio(String valor) {
        return valor == null ? "" : valor;
    }

    public static String oGuion(String valor) {
        return valor == null || valor.isBlank() ? "—" : valor;
    }

    public static String recortar(String valor, int maximo) {
        if (valor == null) {
            return "";
        }
        return valor.length() <= maximo ? valor : valor.substring(0, maximo - 1) + "…";
    }

    public static String sinAcentos(String valor) {
        String normalizado = Normalizer.normalize(valor == null ? "" : valor, Normalizer.Form.NFD);
        return normalizado.replaceAll("\\p{M}", "");
    }

    public static String archivoSeguro(String valor) {
        String base = sinAcentos(limpiar(valor == null ? "" : valor)).toLowerCase(Locale.ROOT);
        base = base.replaceAll("[^a-z0-9._-]+", "-").replaceAll("-{2,}", "-");
        base = base.replaceAll("^-|-$", "");
        return base.isBlank() ? "archivo" : base;
    }

    public static String iniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "?";
        }
        String[] partes = nombre.trim().split("\\s+");
        return (partes[0].substring(0, 1) + (partes.length > 1 ? partes[partes.length - 1].substring(0, 1) : ""))
                .toUpperCase(Locale.ROOT);
    }
}
