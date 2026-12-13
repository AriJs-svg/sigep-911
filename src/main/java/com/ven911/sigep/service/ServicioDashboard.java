package com.ven911.sigep.service;

import com.ven911.sigep.domain.ResumenDashboard;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.DashboardRepositorio;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.security.Permiso;

public final class ServicioDashboard extends ServicioBase {

    private final DashboardRepositorio dashboard;
    private final BienRepositorio bienes;
    private final MovimientoRepositorio movimientos;
    private final ServicioConfiguracion configuracion;

    public ServicioDashboard(DashboardRepositorio dashboard, BienRepositorio bienes,
                             MovimientoRepositorio movimientos, ServicioConfiguracion configuracion,
                             ServicioAuditoria auditoria) {
        super(auditoria);
        this.dashboard = dashboard;
        this.bienes = bienes;
        this.movimientos = movimientos;
        this.configuracion = configuracion;
    }

    public ResumenDashboard resumen() {
        exigir(Permiso.DASHBOARD_VER);
        int diasInspeccion = configuracion.entero("inspeccion.dias_alerta", 30);
        int diasMantenimiento = configuracion.entero("mantenimiento.dias_alerta", 15);
        DashboardRepositorio.Conteos c = dashboard.conteos(diasInspeccion);
        return new ResumenDashboard(
                c.totalBienes(), c.activos(), c.enMantenimiento(), c.pendientesInspeccion(), c.asignados(),
                c.enPrestamo(), c.desincorporacionesPendientes(), c.inspeccionesProximas(),
                c.mantenimientosProximos(), c.valorTotal(),
                movimientos.recientes(8),
                bienes.recientes(6),
                dashboard.alertas(diasInspeccion, diasMantenimiento));
    }
}
