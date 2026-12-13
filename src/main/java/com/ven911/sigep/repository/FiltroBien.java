package com.ven911.sigep.repository;

import com.ven911.sigep.domain.EstadoBien;

/** Criterios de busqueda del inventario. */
public record FiltroBien(
        String texto,
        Integer categoriaId,
        EstadoBien estado,
        Integer ubicacionId,
        boolean incluirDesincorporados) {

    public static FiltroBien vacio() {
        return new FiltroBien(null, null, null, null, false);
    }

    public FiltroBien conTexto(String nuevoTexto) {
        return new FiltroBien(nuevoTexto, categoriaId, estado, ubicacionId, incluirDesincorporados);
    }

    public FiltroBien conCategoria(Integer nuevaCategoria) {
        return new FiltroBien(texto, nuevaCategoria, estado, ubicacionId, incluirDesincorporados);
    }

    public FiltroBien conEstado(EstadoBien nuevoEstado) {
        return new FiltroBien(texto, categoriaId, nuevoEstado, ubicacionId, incluirDesincorporados);
    }

    public FiltroBien conUbicacion(Integer nuevaUbicacion) {
        return new FiltroBien(texto, categoriaId, estado, nuevaUbicacion, incluirDesincorporados);
    }

    public FiltroBien conDesincorporados(boolean incluir) {
        return new FiltroBien(texto, categoriaId, estado, ubicacionId, incluir);
    }
}
