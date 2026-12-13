package com.ven911.sigep.service;

import com.ven911.sigep.domain.Categoria;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.CategoriaRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.util.List;

public final class ServicioCatalogos extends ServicioBase {

    private final CategoriaRepositorio categorias;
    private final BienRepositorio bienes;

    public ServicioCatalogos(CategoriaRepositorio categorias, BienRepositorio bienes, ServicioAuditoria auditoria) {
        super(auditoria);
        this.categorias = categorias;
        this.bienes = bienes;
    }

    public List<Categoria> listar() {
        exigir(Permiso.CATALOGO_VER);
        return categorias.listar();
    }

    public List<Categoria> activas() {
        exigir(Permiso.CATALOGO_VER);
        return categorias.activas();
    }

    public int guardar(Categoria categoria) {
        exigir(Permiso.CATALOGO_GESTIONAR);
        Categoria validada = new Categoria(categoria.id(),
                Validadores.requerido(categoria.codigo(), "codigo de categoria"),
                Validadores.requerido(categoria.nombre(), "nombre de la categoria"),
                categoria.padreId(), null, categoria.vidaUtilMeses(),
                Texto.limpiar(categoria.descripcion()), categoria.activo());
        if (validada.padreId() != null) {
            if (validada.padreId() == validada.id()) {
                throw new ValidacionException("Una categoria no puede ser su propia categoria padre");
            }
            if (categorias.buscarPorId(validada.padreId()).isEmpty()) {
                throw new ValidacionException("padre", "La categoria padre seleccionada no existe");
            }
        }
        if (validada.vidaUtilMeses() != null && validada.vidaUtilMeses() <= 0) {
            throw new ValidacionException("vida util", "La vida util debe ser mayor que cero");
        }
        if (categorias.existeCodigo(validada.codigo(), validada.id() == 0 ? null : validada.id())) {
            throw new ValidacionException("codigo", "Ya existe una categoria con ese codigo");
        }
        if (validada.id() == 0) {
            int id = categorias.insertar(validada);
            auditar("CREAR_CATEGORIA", "categoria", id, validada.nombre());
            return id;
        }
        categorias.actualizar(validada);
        auditar("ACTUALIZAR_CATEGORIA", "categoria", validada.id(), validada.nombre());
        return validada.id();
    }

    public void desactivar(int id) {
        exigir(Permiso.CATALOGO_GESTIONAR);
        Categoria c = categorias.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la categoria indicada"));
        if (categorias.tieneBienes(id)) {
            throw new ValidacionException("La categoria tiene bienes asociados y no puede desactivarse");
        }
        categorias.actualizar(new Categoria(c.id(), c.codigo(), c.nombre(), c.padreId(), c.padreNombre(),
                c.vidaUtilMeses(), c.descripcion(), false));
        auditar("DESACTIVAR_CATEGORIA", "categoria", id, c.nombre());
    }

    public long bienesEnCategoria(int categoriaId) {
        exigir(Permiso.CATALOGO_VER);
        return bienes.contarPorCategoria(categoriaId);
    }
}
