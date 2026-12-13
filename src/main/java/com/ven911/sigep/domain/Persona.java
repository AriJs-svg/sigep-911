package com.ven911.sigep.domain;

public record Persona(
        int id,
        String cedula,
        String nombres,
        String apellidos,
        String cargo,
        String telefono,
        String correo,
        TipoResponsable tipoResponsable,
        boolean activo) {

    public String nombreCompleto() {
        return (nombres + " " + apellidos).trim();
    }

    public String nombreCedula() {
        return nombreCompleto() + " (" + cedula + ")";
    }

    public String iniciales() {
        String[] partes = nombreCompleto().split("\\s+");
        if (partes.length == 0) {
            return "?";
        }
        if (partes.length == 1) {
            return partes[0].substring(0, 1).toUpperCase();
        }
        return (partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1)).toUpperCase();
    }

    @Override
    public String toString() {
        return nombreCedula();
    }
}
