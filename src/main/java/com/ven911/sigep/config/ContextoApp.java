package com.ven911.sigep.config;

import com.ven911.sigep.repository.AsignacionRepositorio;
import com.ven911.sigep.repository.AuditoriaRepositorio;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.CategoriaRepositorio;
import com.ven911.sigep.repository.ConfiguracionRepositorio;
import com.ven911.sigep.repository.DashboardRepositorio;
import com.ven911.sigep.repository.DepartamentoRepositorio;
import com.ven911.sigep.repository.DesincorporacionRepositorio;
import com.ven911.sigep.repository.DocumentoRepositorio;
import com.ven911.sigep.repository.ExpedienteRepositorio;
import com.ven911.sigep.repository.InspeccionRepositorio;
import com.ven911.sigep.repository.MantenimientoRepositorio;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.repository.PersonaRepositorio;
import com.ven911.sigep.repository.PrestamoRepositorio;
import com.ven911.sigep.repository.SedeRepositorio;
import com.ven911.sigep.repository.UbicacionRepositorio;
import com.ven911.sigep.repository.UsuarioRepositorio;
import com.ven911.sigep.security.PasswordHasher;
import com.ven911.sigep.security.ServicioAutenticacion;
import com.ven911.sigep.service.EstadoBienOperativo;
import com.ven911.sigep.service.ServicioAsignaciones;
import com.ven911.sigep.service.ServicioAuditoria;
import com.ven911.sigep.service.ServicioBienes;
import com.ven911.sigep.service.ServicioCatalogos;
import com.ven911.sigep.service.ServicioConfiguracion;
import com.ven911.sigep.service.ServicioDashboard;
import com.ven911.sigep.service.ServicioDepartamentos;
import com.ven911.sigep.service.ServicioDesincorporaciones;
import com.ven911.sigep.service.ServicioDocumentos;
import com.ven911.sigep.service.ServicioExpedientes;
import com.ven911.sigep.service.ServicioInspecciones;
import com.ven911.sigep.service.ServicioMantenimiento;
import com.ven911.sigep.service.ServicioMovimientos;
import com.ven911.sigep.service.ServicioPersonas;
import com.ven911.sigep.service.ServicioPrestamos;
import com.ven911.sigep.service.ServicioReportes;
import com.ven911.sigep.service.ServicioRespaldo;
import com.ven911.sigep.service.ServicioSedes;
import com.ven911.sigep.service.ServicioUbicaciones;
import com.ven911.sigep.service.ServicioUsuarios;

/** Composicion unica de dependencias de la aplicacion. */
public final class ContextoApp {

    private final AppConfig config;
    private final BaseDatos baseDatos;
    private final Migrador migrador;
    private final ServicioAutenticacion autenticacion;
    private final ServicioUsuarios usuarios;
    private final ServicioAuditoria auditoria;
    private final ServicioDashboard dashboard;
    private final ServicioBienes bienes;
    private final ServicioCatalogos catalogos;
    private final ServicioSedes sedes;
    private final ServicioDepartamentos departamentos;
    private final ServicioUbicaciones ubicaciones;
    private final ServicioPersonas personas;
    private final ServicioAsignaciones asignaciones;
    private final ServicioMovimientos movimientos;
    private final ServicioMantenimiento mantenimiento;
    private final ServicioInspecciones inspecciones;
    private final ServicioPrestamos prestamos;
    private final ServicioExpedientes expedientes;
    private final ServicioDocumentos documentos;
    private final ServicioDesincorporaciones desincorporaciones;
    private final ServicioReportes reportes;
    private final ServicioRespaldo respaldos;
    private final ServicioConfiguracion configuracion;

    private ContextoApp(AppConfig config) {
        this.config = config;
        this.baseDatos = new BaseDatos(config.dbPath());
        this.migrador = new Migrador(baseDatos);

        UsuarioRepositorio usuarioRepo = new UsuarioRepositorio(baseDatos);
        PersonaRepositorio personaRepo = new PersonaRepositorio(baseDatos);
        SedeRepositorio sedeRepo = new SedeRepositorio(baseDatos);
        DepartamentoRepositorio departamentoRepo = new DepartamentoRepositorio(baseDatos);
        UbicacionRepositorio ubicacionRepo = new UbicacionRepositorio(baseDatos);
        CategoriaRepositorio categoriaRepo = new CategoriaRepositorio(baseDatos);
        BienRepositorio bienRepo = new BienRepositorio(baseDatos);
        AsignacionRepositorio asignacionRepo = new AsignacionRepositorio(baseDatos);
        MovimientoRepositorio movimientoRepo = new MovimientoRepositorio(baseDatos);
        MantenimientoRepositorio mantenimientoRepo = new MantenimientoRepositorio(baseDatos);
        InspeccionRepositorio inspeccionRepo = new InspeccionRepositorio(baseDatos);
        PrestamoRepositorio prestamoRepo = new PrestamoRepositorio(baseDatos);
        ExpedienteRepositorio expedienteRepo = new ExpedienteRepositorio(baseDatos);
        DocumentoRepositorio documentoRepo = new DocumentoRepositorio(baseDatos);
        DesincorporacionRepositorio desincorporacionRepo = new DesincorporacionRepositorio(baseDatos);
        AuditoriaRepositorio auditoriaRepo = new AuditoriaRepositorio(baseDatos);
        ConfiguracionRepositorio configuracionRepo = new ConfiguracionRepositorio(baseDatos);
        DashboardRepositorio dashboardRepo = new DashboardRepositorio(baseDatos);

        PasswordHasher hasher = new PasswordHasher();
        this.auditoria = new ServicioAuditoria(auditoriaRepo);
        this.configuracion = new ServicioConfiguracion(configuracionRepo, auditoria);
        this.usuarios = new ServicioUsuarios(usuarioRepo, hasher, auditoria);
        this.autenticacion = new ServicioAutenticacion(usuarioRepo, configuracionRepo, hasher, auditoria, baseDatos);
        this.dashboard = new ServicioDashboard(dashboardRepo, bienRepo, movimientoRepo, configuracion, auditoria);
        this.bienes = new ServicioBienes(bienRepo, categoriaRepo, ubicacionRepo, personaRepo, movimientoRepo,
                baseDatos, configuracion, auditoria);
        this.catalogos = new ServicioCatalogos(categoriaRepo, bienRepo, auditoria);
        this.sedes = new ServicioSedes(sedeRepo, departamentoRepo, auditoria);
        this.departamentos = new ServicioDepartamentos(departamentoRepo, sedeRepo, ubicacionRepo, auditoria);
        this.ubicaciones = new ServicioUbicaciones(ubicacionRepo, departamentoRepo, bienRepo, auditoria);
        this.personas = new ServicioPersonas(personaRepo, bienRepo, auditoria);
        EstadoBienOperativo estadoOperativo = new EstadoBienOperativo(asignacionRepo, prestamoRepo);
        this.asignaciones = new ServicioAsignaciones(asignacionRepo, bienRepo, personaRepo, movimientoRepo,
                estadoOperativo, baseDatos, auditoria);
        this.movimientos = new ServicioMovimientos(movimientoRepo, bienRepo, ubicacionRepo, baseDatos, auditoria);
        this.mantenimiento = new ServicioMantenimiento(mantenimientoRepo, bienRepo, movimientoRepo,
                estadoOperativo, baseDatos, auditoria);
        this.inspecciones = new ServicioInspecciones(inspeccionRepo, bienRepo, movimientoRepo, estadoOperativo,
                baseDatos, auditoria);
        this.prestamos = new ServicioPrestamos(prestamoRepo, bienRepo, personaRepo, movimientoRepo,
                estadoOperativo, baseDatos, auditoria);
        this.expedientes = new ServicioExpedientes(expedienteRepo, bienRepo, auditoria);
        this.documentos = new ServicioDocumentos(documentoRepo, bienRepo, expedienteRepo, config, configuracion,
                auditoria);
        this.desincorporaciones = new ServicioDesincorporaciones(desincorporacionRepo, bienRepo, expedienteRepo,
                movimientoRepo, baseDatos, auditoria);
        this.reportes = new ServicioReportes(config, configuracion, bienRepo, movimientoRepo, asignacionRepo,
                mantenimientoRepo, inspeccionRepo, categoriaRepo, auditoria);
        this.respaldos = new ServicioRespaldo(config, baseDatos, auditoria);
    }

    public static ContextoApp crear() {
        return new ContextoApp(AppConfig.crear());
    }

    public void iniciar() {
        try {
            config.prepararCarpetas();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("No se pudieron crear las carpetas de trabajo", e);
        }
        migrador.migrar();
        usuarios.asegurarAdministradorInicial();
    }

    public AppConfig config() {
        return config;
    }

    public BaseDatos baseDatos() {
        return baseDatos;
    }

    public Migrador migrador() {
        return migrador;
    }

    public ServicioAutenticacion autenticacion() {
        return autenticacion;
    }

    public ServicioUsuarios usuarios() {
        return usuarios;
    }

    public ServicioAuditoria auditoria() {
        return auditoria;
    }

    public ServicioDashboard dashboard() {
        return dashboard;
    }

    public ServicioBienes bienes() {
        return bienes;
    }

    public ServicioCatalogos catalogos() {
        return catalogos;
    }

    public ServicioSedes sedes() {
        return sedes;
    }

    public ServicioDepartamentos departamentos() {
        return departamentos;
    }

    public ServicioUbicaciones ubicaciones() {
        return ubicaciones;
    }

    public ServicioPersonas personas() {
        return personas;
    }

    public ServicioAsignaciones asignaciones() {
        return asignaciones;
    }

    public ServicioMovimientos movimientos() {
        return movimientos;
    }

    public ServicioMantenimiento mantenimiento() {
        return mantenimiento;
    }

    public ServicioInspecciones inspecciones() {
        return inspecciones;
    }

    public ServicioPrestamos prestamos() {
        return prestamos;
    }

    public ServicioExpedientes expedientes() {
        return expedientes;
    }

    public ServicioDocumentos documentos() {
        return documentos;
    }

    public ServicioDesincorporaciones desincorporaciones() {
        return desincorporaciones;
    }

    public ServicioReportes reportes() {
        return reportes;
    }

    public ServicioRespaldo respaldos() {
        return respaldos;
    }

    public ServicioConfiguracion configuracion() {
        return configuracion;
    }
}
