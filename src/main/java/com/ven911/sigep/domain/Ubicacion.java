package com.ven911.sigep.domain;

public record Ubicacion(
        int id,
        int departamentoId,
        String departamentoNombre,
        String sedeNombre,
        String codigo,
        String nombre,
        String piso,
        String referencia,
        boolean activo) {

    public String rutaCompleta() {
        return sedeNombre + " / " + departamentoNombre + " / " + nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
