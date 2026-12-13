package com.ven911.sigep.service;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Desincorporacion;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.EstadoDesincorporacion;
import com.ven911.sigep.domain.EstadoExpediente;
import com.ven911.sigep.domain.MotivoDesincorporacion;
import com.ven911.sigep.domain.TipoExpediente;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.DesincorporacionRepositorio;
import com.ven911.sigep.repository.ExpedienteRepositorio;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class ServicioDesincorporaciones extends ServicioBase {

    private final DesincorporacionRepositorio desincorporaciones;
    private final BienRepositorio bienes;
    private final ExpedienteRepositorio expedientes;
    private final MovimientoRepositorio movimientos;
    private final BaseDatos baseDatos;

    public ServicioDesincorporaciones(DesincorporacionRepositorio desincorporaciones, BienRepositorio bienes,
                                      ExpedienteRepositorio expedientes, MovimientoRepositorio movimientos,
                                      BaseDatos baseDatos, ServicioAuditoria auditoria) {
        super(auditoria);
        this.desincorporaciones = desincorporaciones;
        this.bienes = bienes;
        this.expedientes = expedientes;
        this.movimientos = movimientos;
        this.baseDatos = baseDatos;
    }

    public List<Desincorporacion> listar(EstadoDesincorporacion estado, String texto) {
        exigir(Permiso.DESINCORPORACIONES_VER);
        return desincorporaciones.listar(estado, texto);
    }

    public List<Desincorporacion> porBien(int bienId) {
        exigir(Permiso.DESINCORPORACIONES_VER);
        return desincorporaciones.porBien(bienId);
    }

    public int solicitar(int bienId, MotivoDesincorporacion motivo, String descripcion) {
        exigir(Permiso.DESINCORPORACIONES_SOLICITAR);
        if (motivo == null) {
            throw new ValidacionException("motivo", "Debe seleccionar el motivo de la desincorporacion");
        }
        Bien bien = bienes.buscarPorId(bienId)
                .orElseThrow(() -> new ValidacionException("No existe el bien indicado"));
        if (bien.estado() == EstadoBien.DESINCORPORADO) {
            throw new ValidacionException("El bien ya esta desincorporado");
        }
        if (desincorporaciones.abiertaPorBien(bienId).isPresent()) {
            throw new ValidacionException("El bien ya tiene un proceso de desincorporacion en curso");
        }
        String detalle = Validadores.requerido(descripcion, "descripcion y soportes");
        int usuarioId = usuarioActual().id();
        int id = baseDatos.enTransaccion(c -> {
            String codigo = expedientes.siguienteCodigo(LocalDate.now().getYear());
            int expedienteId = expedientes.insertar(c, codigo, bienId, TipoExpediente.DESINCORPORACION,
                    "Desincorporacion de " + bien.codigoPatrimonial() + " - " + bien.nombre(),
                    detalle, EstadoExpediente.ABIERTO, LocalDate.now(), usuarioId);
            return desincorporaciones.insertar(c, bienId, expedienteId, motivo, detalle, LocalDate.now(), usuarioId);
        });
        auditar("SOLICITAR_DESINCORPORACION", "desincorporacion", id,
                bien.codigoPatrimonial() + " · " + motivo.etiqueta());
        return id;
    }

    public void revisar(int id, String dictamen) {
        exigir(Permiso.DESINCORPORACIONES_APROBAR);
        Desincorporacion d = buscar(id);
        if (d.estado() != EstadoDesincorporacion.SOLICITADA) {
            throw new ValidacionException("Solo se pueden revisar solicitudes recien registradas");
        }
        desincorporaciones.cambiarEstado(id, EstadoDesincorporacion.EN_REVISION,
                Validadores.requerido(dictamen, "dictamen"), null, null);
        auditar("REVISAR_DESINCORPORACION", "desincorporacion", id, d.bienCodigo());
    }

    public void aprobar(int id, String dictamen) {
        exigir(Permiso.DESINCORPORACIONES_APROBAR);
        Desincorporacion d = buscar(id);
        if (d.estado() != EstadoDesincorporacion.SOLICITADA && d.estado() != EstadoDesincorporacion.EN_REVISION) {
            throw new ValidacionException("La solicitud no esta en una etapa que permita aprobacion");
        }
        desincorporaciones.cambiarEstado(id, EstadoDesincorporacion.APROBADA,
                Validadores.requerido(dictamen, "dictamen"), usuarioActual().id(), LocalDateTime.now());
        auditar("APROBAR_DESINCORPORACION", "desincorporacion", id, d.bienCodigo() + " · " + dictamen);
    }

    public void rechazar(int id, String dictamen) {
        exigir(Permiso.DESINCORPORACIONES_APROBAR);
        Desincorporacion d = buscar(id);
        if (d.estado() != EstadoDesincorporacion.SOLICITADA && d.estado() != EstadoDesincorporacion.EN_REVISION) {
            throw new ValidacionException("La solicitud no esta en una etapa que permita rechazo");
        }
        desincorporaciones.cambiarEstado(id, EstadoDesincorporacion.RECHAZADA,
                Validadores.requerido(dictamen, "dictamen"), usuarioActual().id(), LocalDateTime.now());
        auditar("RECHAZAR_DESINCORPORACION", "desincorporacion", id, d.bienCodigo() + " · " + dictamen);
    }

    public void ejecutar(int id, String dictamen) {
        exigir(Permiso.DESINCORPORACIONES_APROBAR);
        exigir(Permiso.BIENES_DESINCORPORAR);
        Desincorporacion d = buscar(id);
        if (d.estado() != EstadoDesincorporacion.APROBADA) {
            throw new ValidacionException("Solo se puede ejecutar una desincorporacion aprobada");
        }
        String login = usuarioActual().usuario();
        int usuarioId = usuarioActual().id();
        baseDatos.enTransaccion(c -> {
            desincorporaciones.cambiarEstado(c, id, EstadoDesincorporacion.EJECUTADA,
                    Texto.limpiar(dictamen) == null ? d.dictamen() : dictamen, usuarioId, LocalDateTime.now());
            bienes.cambiarEstado(c, d.bienId(), EstadoBien.DESINCORPORADO, login);
            if (d.expedienteId() != null) {
                expedientes.actualizarEstado(c, d.expedienteId(), EstadoExpediente.CERRADO, LocalDate.now(),
                        "Desincorporacion ejecutada. El codigo patrimonial no se reutilizara.");
            }
            movimientos.insertar(c, d.bienId(), TipoMovimiento.DESINCORPORACION, LocalDate.now(), null, null,
                    null, null, "Bien desincorporado. Motivo: " + d.motivo().etiqueta()
                            + ". Expediente: " + (d.expedienteCodigo() == null ? "sin expediente" : d.expedienteCodigo()),
                    "Desincorporacion #" + id, usuarioId);
            return null;
        });
        auditar("EJECUTAR_DESINCORPORACION", "desincorporacion", id, d.bienCodigo() + " · " + d.motivo().etiqueta());
    }

    private Desincorporacion buscar(int id) {
        return desincorporaciones.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la desincorporacion indicada"));
    }
}
