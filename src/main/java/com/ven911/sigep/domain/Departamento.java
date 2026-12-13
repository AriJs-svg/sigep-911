package com.ven911.sigep.domain;

public record Departamento(
        int id,
        int sedeId,
        String sedeNombre,
        String codigo,
        String nombre,
        String descripcion,
        boolean activo) {

    @Override
    public String toString() {
        return nombre;
    }
}
