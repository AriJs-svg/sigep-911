package com.ven911.sigep.service;

import com.ven911.sigep.domain.EstadoExpediente;
import com.ven911.sigep.domain.Expediente;
import com.ven911.sigep.domain.TipoExpediente;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.ExpedienteRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.time.LocalDate;
import java.util.List;

public final class ServicioExpedientes extends ServicioBase {

    private final ExpedienteRepositorio expedientes;
    private final BienRepositorio bienes;

    public ServicioExpedientes(ExpedienteRepositorio expedientes, BienRepositorio bienes,
                               ServicioAuditoria auditoria) {
        super(auditoria);
        this.expedientes = expedientes;
        this.bienes = bienes;
    }

    public List<Expediente> listar(EstadoExpediente estado, TipoExpediente tipo, Integer bienId, String texto) {
        exigir(Permiso.EXPEDIENTES_VER);
        return expedientes.listar(estado, tipo, bienId, texto);
    }

    public Expediente buscar(int id) {
        exigir(Permiso.EXPEDIENTES_VER);
        return expedientes.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el expediente indicado"));
    }

    public List<Expediente> porBien(int bienId) {
        exigir(Permiso.EXPEDIENTES_VER);
        return expedientes.porBien(bienId);
    }

    public int abrir(Integer bienId, TipoExpediente tipo, String asunto, String descripcion) {
        exigir(Permiso.EXPEDIENTES_GESTIONAR);
        if (tipo == null) {
            throw new ValidacionException("tipo", "Debe seleccionar el tipo de expediente");
        }
        if (bienId != null && bienes.buscarPorId(bienId).isEmpty()) {
            throw new ValidacionException("bien", "El bien indicado no existe");
        }
        String codigo = expedientes.siguienteCodigo(LocalDate.now().getYear());
        int id = expedientes.insertar(codigo, bienId, tipo, Validadores.requerido(asunto, "asunto"),
                Texto.limpiar(descripcion), EstadoExpediente.ABIERTO, LocalDate.now(), usuarioActual().id());
        auditar("ABRIR_EXPEDIENTE", "expediente", id, codigo + " · " + asunto);
        return id;
    }

    public void cambiarEstado(int id, EstadoExpediente estado, String descripcion) {
        exigir(Permiso.EXPEDIENTES_CERRAR);
        Expediente e = buscar(id);
        if (estado == null) {
            throw new ValidacionException("estado", "Debe seleccionar el estado");
        }
        if (e.estado() == EstadoExpediente.CERRADO || e.estado() == EstadoExpediente.ARCHIVADO) {
            throw new ValidacionException("El expediente ya esta cerrado");
        }
        LocalDate cierre = estado == EstadoExpediente.CERRADO || estado == EstadoExpediente.ARCHIVADO
                ? LocalDate.now() : null;
        expedientes.actualizarEstado(id, estado, cierre, Texto.limpiar(descripcion));
        auditar("CAMBIAR_ESTADO_EXPEDIENTE", "expediente", id, e.codigo() + " → " + estado.name());
    }
}
