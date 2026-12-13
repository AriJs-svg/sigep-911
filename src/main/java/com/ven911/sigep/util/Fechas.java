package com.ven911.sigep.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.IsoFields;

public final class Fechas {

    public static final DateTimeFormatter ISO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter ISO_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter VISUAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter VISUAL_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Fechas() {
    }

    public static LocalDate aFecha(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), ISO_FECHA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalDateTime aFechaHora(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(texto.trim(), ISO_FECHA_HORA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String texto(LocalDate fecha) {
        return fecha == null ? null : fecha.format(ISO_FECHA);
    }

    public static String texto(LocalDateTime fecha) {
        return fecha == null ? null : fecha.format(ISO_FECHA_HORA);
    }

    public static String visual(LocalDate fecha) {
        return fecha == null ? "—" : fecha.format(VISUAL);
    }

    public static String visual(LocalDateTime fecha) {
        return fecha == null ? "—" : fecha.format(VISUAL_HORA);
    }

    public static String trimestre(LocalDate fecha) {
        int trimestre = fecha.get(IsoFields.QUARTER_OF_YEAR);
        return fecha.getYear() + "-Q" + trimestre;
    }

    public static LocalDate inicioTrimestre(int anio, int trimestre) {
        return LocalDate.of(anio, (trimestre - 1) * 3 + 1, 1);
    }

    public static LocalDate finTrimestre(int anio, int trimestre) {
        return inicioTrimestre(anio, trimestre).plusMonths(3).minusDays(1);
    }
}
