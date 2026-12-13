package com.ven911.sigep.service;

import com.ven911.sigep.domain.Ubicacion;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.FiltroBien;
import com.ven911.sigep.repository.DepartamentoRepositorio;
import com.ven911.sigep.repository.UbicacionRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.util.List;

public final class ServicioUbicaciones extends ServicioBase {

    private final UbicacionRepositorio ubicaciones;
    private final DepartamentoRepositorio departamentos;
    private final BienRepositorio bienes;

    public ServicioUbicaciones(UbicacionRepositorio ubicaciones, DepartamentoRepositorio departamentos,
                               BienRepositorio bienes, ServicioAuditoria auditoria) {
        super(auditoria);
        this.ubicaciones = ubicaciones;
        this.departamentos = departamentos;
        this.bienes = bienes;
    }

    public List<Ubicacion> listar() {
        exigir(Permiso.UBICACIONES_VER);
        return ubicaciones.listar();
    }

    public List<Ubicacion> activas() {
        exigir(Permiso.UBICACIONES_VER);
        return ubicaciones.activas();
    }

    public Ubicacion buscar(int id) {
        exigir(Permiso.UBICACIONES_VER);
        return ubicaciones.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la ubicacion indicada"));
    }

    public int guardar(Ubicacion ubicacion) {
        exigir(Permiso.UBICACIONES_GESTIONAR);
        if (ubicacion.departamentoId() <= 0 || departamentos.buscarPorId(ubicacion.departamentoId()).isEmpty()) {
            throw new ValidacionException("departamento", "Debe seleccionar un departamento valido");
        }
        Ubicacion validada = new Ubicacion(ubicacion.id(), ubicacion.departamentoId(), null, null,
                Validadores.requerido(ubicacion.codigo(), "codigo de ubicacion"),
                Validadores.requerido(ubicacion.nombre(), "nombre de la ubicacion"),
                Texto.limpiar(ubicacion.piso()), Texto.limpiar(ubicacion.referencia()), ubicacion.activo());
        if (ubicaciones.existeCodigo(validada.departamentoId(), validada.codigo(),
                validada.id() == 0 ? null : validada.id())) {
            throw new ValidacionException("codigo", "Ya existe una ubicacion con ese codigo en el departamento");
        }
        if (validada.id() == 0) {
            int id = ubicaciones.insertar(validada);
            auditar("CREAR_UBICACION", "ubicacion", id, validada.nombre());
            return id;
        }
        ubicaciones.actualizar(validada);
        auditar("ACTUALIZAR_UBICACION", "ubicacion", validada.id(), validada.nombre());
        return validada.id();
    }

    public void desactivar(int id) {
        exigir(Permiso.UBICACIONES_GESTIONAR);
        Ubicacion u = buscar(id);
        long conBienes = bienes.buscar(FiltroBien.vacio().conUbicacion(id).conDesincorporados(true)).size();
        if (conBienes > 0) {
            throw new ValidacionException("La ubicacion tiene bienes registrados. Trasladelos primero.");
        }
        ubicaciones.actualizar(new Ubicacion(u.id(), u.departamentoId(), u.departamentoNombre(), u.sedeNombre(),
                u.codigo(), u.nombre(), u.piso(), u.referencia(), false));
        auditar("DESACTIVAR_UBICACION", "ubicacion", id, u.nombre());
    }
}
