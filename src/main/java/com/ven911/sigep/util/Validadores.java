package com.ven911.sigep.util;

import com.ven911.sigep.exception.ValidacionException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

public final class Validadores {

    private static final Pattern CODIGO_PATRIMONIAL = Pattern.compile("^\\d{9}$");
    private static final Pattern CORREO = Pattern.compile("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern CEDULA = Pattern.compile("^[VEJPG]?[- ]?\\d{6,10}$", Pattern.CASE_INSENSITIVE);

    private Validadores() {
    }

    public static String requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException(campo, "El campo " + campo + " es obligatorio");
        }
        return valor.trim();
    }

    public static String opcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public static int requeridoPositivo(Integer valor, String campo) {
        if (valor == null || valor <= 0) {
            throw new ValidacionException(campo, "Debe seleccionar " + campo);
        }
        return valor;
    }

    public static LocalDate requeridoFecha(LocalDate valor, String campo) {
        if (valor == null) {
            throw new ValidacionException(campo, "Debe indicar " + campo);
        }
        return valor;
    }

    public static BigDecimal requeridoNoNegativo(BigDecimal valor, String campo) {
        if (valor == null) {
            throw new ValidacionException(campo, "El valor de " + campo + " no es valido");
        }
        if (valor.signum() < 0) {
            throw new ValidacionException(campo, "El valor de " + campo + " no puede ser negativo");
        }
        return valor;
    }

    public static String codigoPatrimonial(String valor) {
        String codigo = requerido(valor, "codigo patrimonial");
        if (!CODIGO_PATRIMONIAL.matcher(codigo).matches()) {
            throw new ValidacionException("codigo patrimonial",
                    "El codigo patrimonial debe tener 9 digitos: 3 de categoria general, 2 de subcategoria y 4 de categoria especifica");
        }
        return codigo;
    }

    public static String correo(String valor) {
        String correo = opcional(valor);
        if (correo != null && !CORREO.matcher(correo).matches()) {
            throw new ValidacionException("correo", "El correo electronico no tiene un formato valido");
        }
        return correo;
    }

    public static String cedula(String valor) {
        String cedula = requerido(valor, "cedula");
        if (!CEDULA.matcher(cedula).matches()) {
            throw new ValidacionException("cedula", "La cedula no tiene un formato valido (ej. V-12345678)");
        }
        return cedula.toUpperCase();
    }

    public static String telefono(String valor) {
        String telefono = opcional(valor);
        if (telefono != null && !telefono.matches("^[0-9+()\\-\\s]{7,20}$")) {
            throw new ValidacionException("telefono", "El telefono no tiene un formato valido");
        }
        return telefono;
    }

    public static void rango(LocalDate desde, LocalDate hasta, String mensaje) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new ValidacionException(mensaje);
        }
    }

    public static String usuario(String valor) {
        String usuario = requerido(valor, "usuario");
        if (!usuario.matches("^[a-zA-Z0-9._-]{3,40}$")) {
            throw new ValidacionException("usuario",
                    "El usuario debe tener entre 3 y 40 caracteres alfanumericos, punto, guion o guion bajo");
        }
        return usuario.toLowerCase();
    }
}
