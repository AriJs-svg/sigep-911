package com.ven911.sigep.security;

import com.ven911.sigep.domain.Rol;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Matriz de permisos por rol. Es la unica fuente de verdad: la interfaz y los
 * servicios consultan esta clase, de modo que un permiso no depende del boton.
 */
public final class PoliticaRoles {

    private static final Map<Rol, Set<Permiso>> MATRIZ = new EnumMap<>(Rol.class);

    static {
        MATRIZ.put(Rol.ADMINISTRADOR, Collections.unmodifiableSet(EnumSet.allOf(Permiso.class)));

        EnumSet<Permiso> jefe = EnumSet.complementOf(EnumSet.of(
                Permiso.USUARIOS_ADMINISTRAR,
                Permiso.CONFIGURACION_ADMINISTRAR,
                Permiso.RESPALDOS_GESTIONAR));
        MATRIZ.put(Rol.JEFE_BIENES, Collections.unmodifiableSet(jefe));

        MATRIZ.put(Rol.ASISTENTE, Collections.unmodifiableSet(EnumSet.of(
                Permiso.DASHBOARD_VER,
                Permiso.BIENES_VER, Permiso.BIENES_CREAR, Permiso.BIENES_EDITAR,
                Permiso.CATALOGO_VER,
                Permiso.UBICACIONES_VER,
                Permiso.PERSONAS_VER,
                Permiso.ASIGNACIONES_VER, Permiso.ASIGNACIONES_CREAR,
                Permiso.MOVIMIENTOS_VER, Permiso.MOVIMIENTOS_REGISTRAR,
                Permiso.MANTENIMIENTO_VER,
                Permiso.INSPECCIONES_VER,
                Permiso.PRESTAMOS_VER, Permiso.PRESTAMOS_CREAR,
                Permiso.EXPEDIENTES_VER, Permiso.EXPEDIENTES_GESTIONAR,
                Permiso.DOCUMENTOS_GESTIONAR,
                Permiso.DESINCORPORACIONES_VER, Permiso.DESINCORPORACIONES_SOLICITAR,
                Permiso.REPORTES_VER, Permiso.REPORTES_EXPORTAR,
                Permiso.CONFIGURACION_VER)));
    }

    private PoliticaRoles() {
    }

    public static boolean permite(Rol rol, Permiso permiso) {
        if (rol == null || permiso == null) {
            return false;
        }
        return MATRIZ.getOrDefault(rol, Set.of()).contains(permiso);
    }

    public static Set<Permiso> permisos(Rol rol) {
        return MATRIZ.getOrDefault(rol, Set.of());
    }
}
