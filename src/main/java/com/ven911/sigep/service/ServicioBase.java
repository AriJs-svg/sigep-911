package com.ven911.sigep.service;

import com.ven911.sigep.domain.Usuario;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.Sesion;
import com.ven911.sigep.security.SesionActual;

/** Base de los servicios: sesion vigente, permisos y auditoria. */
public abstract class ServicioBase {

    protected final ServicioAuditoria auditoria;

    protected ServicioBase(ServicioAuditoria auditoria) {
        this.auditoria = auditoria;
    }

    protected Usuario usuarioActual() {
        return Sesion.requerida().usuario();
    }

    protected void exigir(Permiso permiso) {
        SesionActual.exigir(permiso);
    }

    protected void auditar(String accion, String entidad, Integer entidadId, String detalle) {
        auditoria.registrar(accion, entidad, entidadId, detalle);
    }
}
