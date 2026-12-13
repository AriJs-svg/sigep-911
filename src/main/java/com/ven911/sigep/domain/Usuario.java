package com.ven911.sigep.domain;

/** Usuario autenticable. No transporta el hash ni el salt de la contrasena. */
public record Usuario(
        int id,
        String usuario,
        String nombreCompleto,
        Rol rol,
        boolean activo,
        boolean debeCambiarPassword,
        String ultimoAcceso) {

    public String iniciales() {
        String[] partes = nombreCompleto.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0].substring(0, 1).toUpperCase();
        }
        return (partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1)).toUpperCase();
    }
}
