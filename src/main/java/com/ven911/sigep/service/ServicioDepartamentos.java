package com.ven911.sigep.service;

import com.ven911.sigep.domain.Departamento;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.DepartamentoRepositorio;
import com.ven911.sigep.repository.SedeRepositorio;
import com.ven911.sigep.repository.UbicacionRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.util.List;

public final class ServicioDepartamentos extends ServicioBase {

    private final DepartamentoRepositorio departamentos;
    private final SedeRepositorio sedes;
    private final UbicacionRepositorio ubicaciones;

    public ServicioDepartamentos(DepartamentoRepositorio departamentos, SedeRepositorio sedes,
                                 UbicacionRepositorio ubicaciones, ServicioAuditoria auditoria) {
        super(auditoria);
        this.departamentos = departamentos;
        this.sedes = sedes;
        this.ubicaciones = ubicaciones;
    }

    public List<Departamento> listar() {
        exigir(Permiso.UBICACIONES_VER);
        return departamentos.listar();
    }

    public List<Departamento> porSede(int sedeId) {
        exigir(Permiso.UBICACIONES_VER);
        return departamentos.porSede(sedeId);
    }

    public int guardar(Departamento departamento) {
        exigir(Permiso.UBICACIONES_GESTIONAR);
        if (departamento.sedeId() <= 0 || sedes.buscarPorId(departamento.sedeId()).isEmpty()) {
            throw new ValidacionException("sede", "Debe seleccionar una sede valida");
        }
        Departamento validado = new Departamento(departamento.id(), departamento.sedeId(), null,
                Validadores.requerido(departamento.codigo(), "codigo de departamento"),
                Validadores.requerido(departamento.nombre(), "nombre del departamento"),
                Texto.limpiar(departamento.descripcion()), departamento.activo());
        if (departamentos.existeCodigo(validado.sedeId(), validado.codigo(),
                validado.id() == 0 ? null : validado.id())) {
            throw new ValidacionException("codigo", "Ya existe un departamento con ese codigo en la sede");
        }
        if (validado.id() == 0) {
            int id = departamentos.insertar(validado);
            auditar("CREAR_DEPARTAMENTO", "departamento", id, validado.nombre());
            return id;
        }
        departamentos.actualizar(validado);
        auditar("ACTUALIZAR_DEPARTAMENTO", "departamento", validado.id(), validado.nombre());
        return validado.id();
    }

    public void desactivar(int id) {
        exigir(Permiso.UBICACIONES_GESTIONAR);
        Departamento d = departamentos.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el departamento indicado"));
        long activas = ubicaciones.listar().stream()
                .filter(u -> u.departamentoId() == id && u.activo()).count();
        if (activas > 0) {
            throw new ValidacionException("El departamento tiene ubicaciones activas. Desactivelas primero.");
        }
        departamentos.actualizar(new Departamento(d.id(), d.sedeId(), d.sedeNombre(), d.codigo(), d.nombre(),
                d.descripcion(), false));
        auditar("DESACTIVAR_DEPARTAMENTO", "departamento", id, d.nombre());
    }
}
