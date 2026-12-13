package com.ven911.sigep.domain;

public record Categoria(
        int id,
        String codigo,
        String nombre,
        Integer padreId,
        String padreNombre,
        Integer vidaUtilMeses,
        String descripcion,
        boolean activo) {

    @Override
    public String toString() {
        return nombre;
    }
}
