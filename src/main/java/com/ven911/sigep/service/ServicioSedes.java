package com.ven911.sigep.service;

import com.ven911.sigep.domain.Sede;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.DepartamentoRepositorio;
import com.ven911.sigep.repository.SedeRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.util.List;

public final class ServicioSedes extends ServicioBase {

    private final SedeRepositorio sedes;
    private final DepartamentoRepositorio departamentos;

    public ServicioSedes(SedeRepositorio sedes, DepartamentoRepositorio departamentos, ServicioAuditoria auditoria) {
        super(auditoria);
        this.sedes = sedes;
        this.departamentos = departamentos;
    }

    public List<Sede> listar() {
        exigir(Permiso.UBICACIONES_VER);
        return sedes.listar();
    }

    public List<Sede> activas() {
        exigir(Permiso.UBICACIONES_VER);
        return sedes.activas();
    }

    public int guardar(Sede sede) {
        exigir(Permiso.UBICACIONES_GESTIONAR);
        Sede validada = new Sede(sede.id(), Validadores.requerido(sede.codigo(), "codigo de sede"),
                Validadores.requerido(sede.nombre(), "nombre de la sede"), Texto.limpiar(sede.direccion()),
                Validadores.telefono(sede.telefono()), sede.activo());
        if (sedes.existeCodigo(validada.codigo(), validada.id() == 0 ? null : validada.id())) {
            throw new ValidacionException("codigo", "Ya existe una sede con ese codigo");
        }
        if (validada.id() == 0) {
            int id = sedes.insertar(validada);
            auditar("CREAR_SEDE", "sede", id, validada.nombre());
            return id;
        }
        sedes.actualizar(validada);
        auditar("ACTUALIZAR_SEDE", "sede", validada.id(), validada.nombre());
        return validada.id();
    }

    public void desactivar(int id) {
        exigir(Permiso.UBICACIONES_GESTIONAR);
        Sede sede = sedes.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la sede indicada"));
        long activos = departamentos.porSede(id).stream().filter(d -> d.activo()).count();
        if (activos > 0) {
            throw new ValidacionException("La sede tiene departamentos activos. Desactivelos primero.");
        }
        sedes.actualizar(new Sede(sede.id(), sede.codigo(), sede.nombre(), sede.direccion(), sede.telefono(), false));
        auditar("DESACTIVAR_SEDE", "sede", id, sede.nombre());
    }
}
