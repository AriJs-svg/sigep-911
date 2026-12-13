package com.ven911.sigep.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.util.Locale;

public final class Dinero {

    private static final Locale LOCALE = Locale.forLanguageTag("es-VE");

    private Dinero() {
    }

    public static BigDecimal aDecimal(String texto) {
        if (texto == null || texto.isBlank()) {
            return BigDecimal.ZERO;
        }
        String limpio = texto.trim().replace(" ", "");
        if (limpio.contains(",") && limpio.contains(".")) {
            limpio = limpio.replace(".", "").replace(",", ".");
        } else if (limpio.contains(",")) {
            limpio = limpio.replace(",", ".");
        }
        try {
            return new BigDecimal(limpio).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String formatear(BigDecimal valor) {
        if (valor == null) {
            return "0,00";
        }
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(LOCALE));
        return formato.format(valor);
    }

    public static String formatear(BigDecimal valor, String moneda) {
        String sufijo = switch (moneda == null ? "VES" : moneda) {
            case "USD" -> " USD";
            case "EUR" -> " EUR";
            default -> " Bs.";
        };
        return formatear(valor) + sufijo;
    }

    public static BigDecimal parsearVisual(String texto) throws ParseException {
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(LOCALE));
        formato.setParseBigDecimal(true);
        return (BigDecimal) formato.parse(texto);
    }
}
