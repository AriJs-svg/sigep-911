package com.ven911.sigep.service;

import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.PersonaRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.util.List;

public final class ServicioPersonas extends ServicioBase {

    private final PersonaRepositorio personas;
    private final BienRepositorio bienes;

    public ServicioPersonas(PersonaRepositorio personas, BienRepositorio bienes, ServicioAuditoria auditoria) {
        super(auditoria);
        this.personas = personas;
        this.bienes = bienes;
    }

    public List<Persona> listar(String filtro) {
        exigir(Permiso.PERSONAS_VER);
        return personas.listar(filtro);
    }

    public List<Persona> activas() {
        exigir(Permiso.PERSONAS_VER);
        return personas.activas();
    }

    public Persona buscar(int id) {
        exigir(Permiso.PERSONAS_VER);
        return personas.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la persona indicada"));
    }

    public int guardar(Persona persona) {
        exigir(Permiso.PERSONAS_GESTIONAR);
        Persona validada = new Persona(
                persona.id(),
                Validadores.cedula(persona.cedula()),
                Validadores.requerido(persona.nombres(), "nombres"),
                Validadores.requerido(persona.apellidos(), "apellidos"),
                Texto.limpiar(persona.cargo()),
                Validadores.telefono(persona.telefono()),
                Validadores.correo(persona.correo()),
                persona.tipoResponsable(),
                persona.activo());
        if (personas.existeCedula(validada.cedula(), validada.id() == 0 ? null : validada.id())) {
            throw new ValidacionException("cedula", "Ya existe una persona registrada con esa cedula");
        }
        if (validada.id() == 0) {
            int id = personas.insertar(validada);
            auditar("CREAR_PERSONA", "persona", id, validada.nombreCedula());
            return id;
        }
        personas.actualizar(validada);
        auditar("ACTUALIZAR_PERSONA", "persona", validada.id(), validada.nombreCedula());
        return validada.id();
    }

    public void desactivar(int id) {
        exigir(Permiso.PERSONAS_GESTIONAR);
        Persona persona = buscar(id);
        long bienesAsignados = bienes.dePersona(id).size();
        if (bienesAsignados > 0) {
            throw new ValidacionException(
                    "La persona tiene " + bienesAsignados + " bien(es) bajo su responsabilidad. Reasignelos antes.");
        }
        personas.actualizar(new Persona(persona.id(), persona.cedula(), persona.nombres(), persona.apellidos(),
                persona.cargo(), persona.telefono(), persona.correo(), persona.tipoResponsable(), false));
        auditar("DESACTIVAR_PERSONA", "persona", id, persona.nombreCedula());
    }
}
