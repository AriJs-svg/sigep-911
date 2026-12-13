package com.ven911.sigep.security;

/** Permisos atiendidos por la capa de servicio. */
public enum Permiso {
    DASHBOARD_VER("Dashboard", "Consultar"),

    BIENES_VER("Bienes", "Consultar"),
    BIENES_CREAR("Bienes", "Registrar"),
    BIENES_EDITAR("Bienes", "Editar"),
    BIENES_DESINCORPORAR("Bienes", "Desincorporar"),

    CATALOGO_VER("Catalogo", "Consultar"),
    CATALOGO_GESTIONAR("Catalogo", "Gestionar"),

    UBICACIONES_VER("Ubicaciones", "Consultar"),
    UBICACIONES_GESTIONAR("Ubicaciones", "Gestionar"),

    PERSONAS_VER("Personas", "Consultar"),
    PERSONAS_GESTIONAR("Personas", "Gestionar"),

    ASIGNACIONES_VER("Asignaciones", "Consultar"),
    ASIGNACIONES_CREAR("Asignaciones", "Preparar"),
    ASIGNACIONES_CERRAR("Asignaciones", "Cerrar"),
    ASIGNACIONES_APROBAR("Asignaciones", "Autorizar"),

    MOVIMIENTOS_VER("Movimientos", "Consultar"),
    MOVIMIENTOS_REGISTRAR("Movimientos", "Registrar"),

    MANTENIMIENTO_VER("Mantenimiento", "Consultar"),
    MANTENIMIENTO_GESTIONAR("Mantenimiento", "Gestionar"),

    INSPECCIONES_VER("Inspecciones", "Consultar"),
    INSPECCIONES_GESTIONAR("Inspecciones", "Gestionar"),

    PRESTAMOS_VER("Prestamos", "Consultar"),
    PRESTAMOS_CREAR("Prestamos", "Preparar"),
    PRESTAMOS_CERRAR("Prestamos", "Cerrar"),
    PRESTAMOS_APROBAR("Prestamos", "Autorizar"),

    EXPEDIENTES_VER("Expedientes", "Consultar"),
    EXPEDIENTES_GESTIONAR("Expedientes", "Gestionar"),
    EXPEDIENTES_CERRAR("Expedientes", "Cerrar o archivar"),
    DOCUMENTOS_GESTIONAR("Documentos", "Adjuntar"),
    DOCUMENTOS_ELIMINAR("Documentos", "Eliminar"),

    DESINCORPORACIONES_VER("Desincorporaciones", "Consultar"),
    DESINCORPORACIONES_SOLICITAR("Desincorporaciones", "Solicitar"),
    DESINCORPORACIONES_APROBAR("Desincorporaciones", "Autorizar"),

    REPORTES_VER("Reportes", "Consultar"),
    REPORTES_EXPORTAR("Reportes", "Exportar"),

    USUARIOS_ADMINISTRAR("Usuarios", "Administrar"),

    CONFIGURACION_VER("Configuracion", "Consultar"),
    CONFIGURACION_ADMINISTRAR("Configuracion", "Modificar"),
    RESPALDOS_GESTIONAR("Respaldos", "Gestionar"),

    AUDITORIA_VER("Auditoria", "Consultar");

    private final String modulo;
    private final String accion;

    Permiso(String modulo, String accion) {
        this.modulo = modulo;
        this.accion = accion;
    }

    public String modulo() {
        return modulo;
    }

    public String accion() {
        return accion;
    }

    public String descripcion() {
        return modulo + ": " + accion.toLowerCase();
    }
}
