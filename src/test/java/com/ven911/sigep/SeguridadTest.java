package com.ven911.sigep;

import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.exception.AutenticacionException;
import com.ven911.sigep.exception.PermisoDenegadoException;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.security.PasswordHasher;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.PoliticaRoles;
import com.ven911.sigep.security.Sesion;
import com.ven911.sigep.security.SesionActual;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeguridadTest extends BasePrueba {

    @Test
    void elHashUsaSaltYNoGuardaLaContrasena() {
        PasswordHasher hasher = new PasswordHasher();
        PasswordHasher.Hash primero = hasher.hashear("ClaveSegura911*");
        PasswordHasher.Hash segundo = hasher.hashear("ClaveSegura911*");

        assertNotEquals("ClaveSegura911*", primero.hash());
        assertNotEquals(primero.salt(), segundo.salt());
        assertNotEquals(primero.hash(), segundo.hash());
        assertTrue(hasher.verificar("ClaveSegura911*", primero.hash(), primero.salt()));
        assertFalse(hasher.verificar("OtraClave911*", primero.hash(), primero.salt()));
        assertThrows(ValidacionException.class, () -> PasswordHasher.validarFortaleza("corta"));
    }

    @Test
    void existenExactamenteTresRolesConLaMatrizEsperada() {
        assertEquals(EnumSet.allOf(Rol.class), EnumSet.of(Rol.ADMINISTRADOR, Rol.JEFE_BIENES, Rol.ASISTENTE));
        assertEquals(Permiso.values().length, PoliticaRoles.permisos(Rol.ADMINISTRADOR).size());
        assertFalse(PoliticaRoles.permite(Rol.JEFE_BIENES, Permiso.USUARIOS_ADMINISTRAR));
        assertFalse(PoliticaRoles.permite(Rol.JEFE_BIENES, Permiso.CONFIGURACION_ADMINISTRAR));
        assertFalse(PoliticaRoles.permite(Rol.JEFE_BIENES, Permiso.RESPALDOS_GESTIONAR));
        assertTrue(PoliticaRoles.permite(Rol.JEFE_BIENES, Permiso.BIENES_DESINCORPORAR));
        assertTrue(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.BIENES_CREAR));
        assertTrue(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.DESINCORPORACIONES_SOLICITAR));
        assertFalse(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.DESINCORPORACIONES_APROBAR));
        assertFalse(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.BIENES_DESINCORPORAR));
        assertTrue(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.DOCUMENTOS_GESTIONAR));
        assertFalse(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.DOCUMENTOS_ELIMINAR));
        assertTrue(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.EXPEDIENTES_GESTIONAR));
        assertFalse(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.EXPEDIENTES_CERRAR));
        assertFalse(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.USUARIOS_ADMINISTRAR));
        assertFalse(PoliticaRoles.permite(Rol.ASISTENTE, Permiso.RESPALDOS_GESTIONAR));
    }

    @Test
    void elAdministradorInicialDebeCambiarSuContrasena() {
        Sesion sesion = SesionActual.actual();
        assertEquals(Rol.ADMINISTRADOR, sesion.rol());
        assertTrue(sesion.usuario().debeCambiarPassword());
        assertTrue(sesion.puede(Permiso.USUARIOS_ADMINISTRAR));
        assertTrue(sesion.puede(Permiso.BIENES_DESINCORPORAR));
    }

    @Test
    void validaCredencialesYRegistraElIntentoFallido() {
        ctx.autenticacion().cerrarSesion();
        assertThrows(AutenticacionException.class,
                () -> ctx.autenticacion().iniciarSesion("admin", "Incorrecta911*"));
        assertFalse(SesionActual.haySesion());

        ctx.autenticacion().iniciarSesion("admin", "Admin911*");
        assertTrue(SesionActual.haySesion());
        assertTrue(ctx.auditoria().consultar("LOGIN_FALLIDO", null, null, 10).size() >= 1);
    }

    @Test
    void cambiaLaContrasenaYExigeLaNueva() {
        ctx.autenticacion().cambiarPassword("Admin911*", "NuevaClave911*", "NuevaClave911*");
        ctx.autenticacion().cerrarSesion();

        assertThrows(AutenticacionException.class,
                () -> ctx.autenticacion().iniciarSesion("admin", "Admin911*"));
        Sesion sesion = ctx.autenticacion().iniciarSesion("admin", "NuevaClave911*");
        assertFalse(sesion.usuario().debeCambiarPassword());
    }

    @Test
    void elRegistroDesdeLoginNoExigeCambioDeContrasena() {
        int id = ctx.usuarios().registrarDesdeLogin("jefe.registro", "Jefe Registrado",
                Rol.JEFE_BIENES, "Registro911*", "Registro911*");
        ctx.autenticacion().cerrarSesion();
        Sesion sesion = ctx.autenticacion().iniciarSesion("jefe.registro", "Registro911*");

        assertEquals(id, sesion.usuario().id());
        assertEquals(Rol.JEFE_BIENES, sesion.rol());
        assertFalse(sesion.usuario().debeCambiarPassword());
        assertTrue(ctx.auditoria().consultar("REGISTRO_USUARIO", null, null, 10).size() >= 1);
    }

    @Test
    void elAsistenteNoPuedeAdministrarUsuariosNiRespaldos() {
        ctx.usuarios().crear("asistente1", "Asistente de Bienes", Rol.ASISTENTE,
                "Asistente911*", "Asistente911*");
        ctx.autenticacion().cerrarSesion();
        ctx.autenticacion().iniciarSesion("asistente1", "Asistente911*");

        assertThrows(PermisoDenegadoException.class, () -> ctx.usuarios().listar());
        assertThrows(PermisoDenegadoException.class, () -> ctx.respaldos().crear());
        assertThrows(PermisoDenegadoException.class, () -> ctx.configuracion().guardar("x", "y"));
    }

    @Test
    void elJefeNoPuedeAdministrarUsuariosNiConfiguracionTecnica() {
        ctx.usuarios().crear("jefe1", "Jefe de Bienes", Rol.JEFE_BIENES,
                "JefeBienes911*", "JefeBienes911*");
        ctx.autenticacion().cerrarSesion();
        ctx.autenticacion().iniciarSesion("jefe1", "JefeBienes911*");

        assertThrows(PermisoDenegadoException.class, () -> ctx.usuarios().listar());
        assertThrows(PermisoDenegadoException.class, () -> ctx.configuracion().guardar("x", "y"));
        assertThrows(PermisoDenegadoException.class, () -> ctx.respaldos().crear());
    }
}
