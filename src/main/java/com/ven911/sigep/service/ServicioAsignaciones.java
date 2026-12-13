package com.ven911.sigep.service;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Asignacion;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.EstadoAsignacion;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.TipoAsignacion;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.AsignacionRepositorio;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.repository.PersonaRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.util.Texto;
import com.ven911.sigep.util.Validadores;

import java.time.LocalDate;
import java.util.List;

public final class ServicioAsignaciones extends ServicioBase {

    private final AsignacionRepositorio asignaciones;
    private final BienRepositorio bienes;
    private final PersonaRepositorio personas;
    private final MovimientoRepositorio movimientos;
    private final EstadoBienOperativo estadoOperativo;
    private final BaseDatos baseDatos;

    public ServicioAsignaciones(AsignacionRepositorio asignaciones, BienRepositorio bienes,
                                PersonaRepositorio personas, MovimientoRepositorio movimientos,
                                EstadoBienOperativo estadoOperativo, BaseDatos baseDatos,
                                ServicioAuditoria auditoria) {
        super(auditoria);
        this.asignaciones = asignaciones;
        this.bienes = bienes;
        this.personas = personas;
        this.movimientos = movimientos;
        this.estadoOperativo = estadoOperativo;
        this.baseDatos = baseDatos;
    }

    public List<Asignacion> listar(Integer bienId, EstadoAsignacion estado, String texto) {
        exigir(Permiso.ASIGNACIONES_VER);
        return asignaciones.listar(bienId, estado, texto);
    }

    public List<Asignacion> porBien(int bienId) {
        exigir(Permiso.ASIGNACIONES_VER);
        return asignaciones.porBien(bienId);
    }

    public int crear(int bienId, int personaId, TipoAsignacion tipo, LocalDate entrega, String acta,
                     String observaciones) {
        exigir(Permiso.ASIGNACIONES_CREAR);
        Bien bien = bienes.buscarPorId(bienId)
                .orElseThrow(() -> new ValidacionException("No existe el bien indicado"));
        if (bien.estado() == EstadoBien.DESINCORPORADO || bien.estado() == EstadoBien.EXTRAVIADO) {
            throw new ValidacionException("No se puede asignar un bien desincorporado o extraviado");
        }
        Persona persona = personas.buscarPorId(personaId)
                .orElseThrow(() -> new ValidacionException("No existe la persona indicada"));
        if (!persona.activo()) {
            throw new ValidacionException("La persona seleccionada esta inactiva");
        }
        if (asignaciones.vigentePorBien(bienId, tipo).isPresent()) {
            throw new ValidacionException("El bien ya tiene una asignacion vigente de tipo " + tipo.etiqueta());
        }
        LocalDate fecha = Validadores.requeridoFecha(entrega, "fecha de entrega");
        if (fecha.isAfter(LocalDate.now())) {
            throw new ValidacionException("fecha de entrega", "La fecha de entrega no puede ser futura");
        }
        String numeroActa = Texto.limpiar(acta);
        if (numeroActa == null) {
            numeroActa = "ACTA-" + bien.codigoPatrimonial() + "-" + fecha;
        }
        final String actaFinal = numeroActa;
        boolean aprobar = SesionActual.actual().puede(Permiso.ASIGNACIONES_APROBAR);
        int usuarioId = usuarioActual().id();
        String login = usuarioActual().usuario();
        int id = baseDatos.enTransaccion(c -> {
            int nuevoId = asignaciones.insertar(c, bienId, personaId, tipo, fecha, actaFinal,
                    Texto.limpiar(observaciones), usuarioId);
            if (aprobar) {
                aplicar(c, nuevoId, bien, tipo, personaId, login, usuarioId);
            }
            return nuevoId;
        });
        auditar(aprobar ? "CREAR_ASIGNACION" : "SOLICITAR_ASIGNACION", "asignacion", id,
                tipo.etiqueta() + " de " + bien.codigoPatrimonial() + " a " + persona.nombreCompleto()
                        + (aprobar ? "" : " (pendiente de autorizacion)"));
        return id;
    }

    public void aprobar(int id, String acta) {
        exigir(Permiso.ASIGNACIONES_APROBAR);
        Asignacion asignacion = asignaciones.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la asignacion indicada"));
        if (asignacion.estado() != EstadoAsignacion.PENDIENTE) {
            throw new ValidacionException("Solo se pueden aprobar asignaciones pendientes");
        }
        Bien bien = bienes.buscarPorId(asignacion.bienId())
                .orElseThrow(() -> new ValidacionException("No existe el bien de la asignacion"));
        baseDatos.enTransaccion(c -> {
            asignaciones.aprobar(c, id, Texto.limpiar(acta));
            aplicar(c, id, bien, asignacion.tipo(), asignacion.personaId(), usuarioActual().usuario(),
                    usuarioActual().id());
            return null;
        });
        auditar("APROBAR_ASIGNACION", "asignacion", id,
                asignacion.bienCodigo() + " a " + asignacion.personaNombre());
    }

    private void aplicar(java.sql.Connection c, int id, Bien bien, TipoAsignacion tipo, int personaId, String login,
                         int usuarioId) throws java.sql.SQLException {
        bienes.actualizarResponsable(c, bien.id(), tipo, personaId, login);
        bienes.cambiarEstado(c, bien.id(), EstadoBien.ASIGNADO, login);
        movimientos.insertar(c, bien.id(), TipoMovimiento.ASIGNACION, LocalDate.now(), bien.ubicacionId(),
                bien.ubicacionId(), null, personaId, "Asignacion " + tipo.etiqueta() + " del bien",
                "Asignacion #" + id, usuarioId);
    }

    public void cerrar(int id, LocalDate devolucion, String observaciones) {
        exigir(Permiso.ASIGNACIONES_CERRAR);
        Asignacion asignacion = asignaciones.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la asignacion indicada"));
        if (asignacion.estado() != EstadoAsignacion.VIGENTE) {
            throw new ValidacionException("Solo se pueden cerrar asignaciones vigentes");
        }
        LocalDate fecha = Validadores.requeridoFecha(devolucion, "fecha de devolucion");
        if (fecha.isBefore(asignacion.fechaEntrega())) {
            throw new ValidacionException("fecha de devolucion",
                    "La devolucion no puede ser anterior a la entrega");
        }
        String login = usuarioActual().usuario();
        baseDatos.enTransaccion(c -> {
            asignaciones.cerrar(c, id, fecha, EstadoAsignacion.DEVUELTA, Texto.limpiar(observaciones));
            bienes.actualizarResponsable(c, asignacion.bienId(), asignacion.tipo(), null, login);
            bienes.cambiarEstado(c, asignacion.bienId(),
                    estadoOperativo.calcular(c, asignacion.bienId(), id, null), login);
            movimientos.insertar(c, asignacion.bienId(), TipoMovimiento.DEVOLUCION, fecha, null, null,
                    asignacion.personaId(), null, "Devolucion del bien por cierre de asignacion",
                    "Asignacion #" + id, usuarioActual().id());
            return null;
        });
        auditar("CERRAR_ASIGNACION", "asignacion", id,
                asignacion.bienCodigo() + " · " + asignacion.personaNombre());
    }

    public void anular(int id, String motivo) {
        exigir(Permiso.ASIGNACIONES_APROBAR);
        Asignacion asignacion = asignaciones.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la asignacion indicada"));
        if (asignacion.estado() != EstadoAsignacion.PENDIENTE) {
            throw new ValidacionException("Solo se pueden anular asignaciones pendientes");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new ValidacionException("motivo", "Debe indicar el motivo de la anulacion");
        }
        baseDatos.enTransaccion(c -> {
            asignaciones.anular(c, id, motivo);
            return null;
        });
        auditar("ANULAR_ASIGNACION", "asignacion", id, motivo);
    }
}
