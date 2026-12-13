package com.ven911.sigep.service;

import com.ven911.sigep.domain.RegistroAuditoria;
import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.domain.Usuario;
import com.ven911.sigep.repository.AuditoriaRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.time.LocalDateTime;
import java.util.List;

/** Registro de trazabilidad. Un fallo de auditoria nunca interrumpe la operacion de negocio. */
public final class ServicioAuditoria {

    private static final Logger LOG = LoggerFactory.getLogger(ServicioAuditoria.class);

    private final AuditoriaRepositorio repositorio;
    private final String equipo;

    public ServicioAuditoria(AuditoriaRepositorio repositorio) {
        this.repositorio = repositorio;
        this.equipo = nombreEquipo();
    }

    public void registrar(String accion, String entidad, Integer entidadId, String detalle) {
        Usuario usuario = SesionActual.haySesion() ? SesionActual.actual().usuario() : null;
        registrarConUsuario(usuario, accion, entidad, entidadId, detalle);
    }

    public void registrarConUsuario(Usuario usuario, String accion, String entidad, Integer entidadId,
                                    String detalle) {
        try {
            repositorio.registrar(
                    usuario == null ? null : usuario.id(),
                    usuario == null ? "sistema" : usuario.usuario(),
                    usuario == null ? null : usuario.rol(),
                    accion, entidad, entidadId, detalle, equipo);
        } catch (RuntimeException e) {
            LOG.error("No se pudo registrar la auditoria: {} {} {}", accion, entidad, detalle, e);
        }
    }

    public void registrarSistema(String accion, String entidad, Integer entidadId, String detalle) {
        registrarConUsuario(null, accion, entidad, entidadId, detalle);
    }

    public List<RegistroAuditoria> consultar(String texto, String entidad, LocalDateTime desde, int limite) {
        SesionActual.exigir(Permiso.AUDITORIA_VER);
        return repositorio.listar(texto, entidad, desde, limite);
    }

    public List<String> entidades() {
        SesionActual.exigir(Permiso.AUDITORIA_VER);
        return repositorio.entidades();
    }

    public long total() {
        return repositorio.contar();
    }

    private static String nombreEquipo() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return System.getProperty("os.name", "desconocido");
        }
    }
}
