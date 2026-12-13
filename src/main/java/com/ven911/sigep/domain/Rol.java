package com.ven911.sigep.domain;

/** Roles de acceso del sistema. No existen otros perfiles de acceso. */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    JEFE_BIENES("Jefe de Bienes"),
    ASISTENTE("Asistente");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
