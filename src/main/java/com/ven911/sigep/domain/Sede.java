package com.ven911.sigep.domain;

public record Sede(
        int id,
        String codigo,
        String nombre,
        String direccion,
        String telefono,
        boolean activo) {

    @Override
    public String toString() {
        return nombre;
    }
}
