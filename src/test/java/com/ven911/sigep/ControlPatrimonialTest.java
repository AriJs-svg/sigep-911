package com.ven911.sigep;

import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.CondicionFisica;
import com.ven911.sigep.domain.EstadoAsignacion;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.EstadoExpediente;
import com.ven911.sigep.domain.EstadoMantenimiento;
import com.ven911.sigep.domain.MotivoDesincorporacion;
import com.ven911.sigep.domain.ResultadoInspeccion;
import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.domain.TipoAsignacion;
import com.ven911.sigep.domain.TipoMantenimiento;
import com.ven911.sigep.domain.TipoExpediente;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.exception.PermisoDenegadoException;
import com.ven911.sigep.exception.ValidacionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControlPatrimonialTest extends BasePrueba {

    @Test
    void registraYCIerraAsignacionesConservandoElHistorial() {
        int bien = crearBien("Bien para asignacion");
        int asignacion = ctx.asignaciones().crear(bien, personaId(), TipoAsignacion.USO,
                LocalDate.now(), "ACTA-001", "Entrega inicial");

        assertEquals(EstadoBien.ASIGNADO, ctx.bienes().buscar(bien).estado());
        assertThrows(ValidacionException.class, () -> ctx.asignaciones().crear(bien, personaId(),
                TipoAsignacion.USO, LocalDate.now(), "ACTA-002", null));

        ctx.asignaciones().cerrar(asignacion, LocalDate.now(), "Devuelto en buen estado");

        assertEquals(EstadoBien.ACTIVO, ctx.bienes().buscar(bien).estado());
        assertEquals(1, ctx.asignaciones().porBien(bien).size());
        assertEquals(EstadoAsignacion.DEVUELTA, ctx.asignaciones().porBien(bien).get(0).estado());
        assertTrue(ctx.movimientos().porBien(bien).stream()
                .anyMatch(m -> m.tipo() == TipoMovimiento.ASIGNACION));
        assertTrue(ctx.movimientos().porBien(bien).stream()
                .anyMatch(m -> m.tipo() == TipoMovimiento.DEVOLUCION));
    }

    @Test
    void conservaLaFotoPrincipalAlEditarElBien() {
        int id = crearBien("Bien con fotografia");
        Bien original = ctx.bienes().buscar(id);
        String ruta = "bienes/" + original.codigoPatrimonial() + "/foto.jpg";
        ctx.bienes().guardar(original.comoBuilder().fotoPrincipal(ruta).build(), null);
        assertEquals(ruta, ctx.bienes().buscar(id).fotoPrincipal());

        ctx.bienes().guardar(ctx.bienes().buscar(id).comoBuilder()
                .nombre("Bien con fotografia editado").fotoPrincipal(null).build(), null);

        assertEquals(ruta, ctx.bienes().buscar(id).fotoPrincipal());
        assertEquals("Bien con fotografia editado", ctx.bienes().buscar(id).nombre());
        assertNotNull(ctx.bienes().buscar(id).fotoPrincipal());
    }

    @Test
    void registraTrasladosYActualizaLaUbicacion() {
        int bien = crearBien("Bien para traslado");
        int destino = crearUbicacion(departamentoId(), "UBI-02", "Oficina de sistemas");

        ctx.movimientos().registrar(bien, TipoMovimiento.TRASLADO, LocalDate.now(), destino, null,
                "Traslado por reubicacion", "MEMO-01");

        assertEquals(destino, ctx.bienes().buscar(bien).ubicacionId());
        assertTrue(ctx.movimientos().porBien(bien).stream()
                .anyMatch(m -> m.tipo() == TipoMovimiento.TRASLADO && "MEMO-01".equals(m.referencia())));
        assertThrows(ValidacionException.class, () -> ctx.movimientos().registrar(bien,
                TipoMovimiento.TRASLADO, LocalDate.now(), destino, null, "Repetido", null));
    }

    @Test
    void programaYFinalizaMantenimientoConTrazabilidad() {
        int bien = crearBien("Equipo con mantenimiento");
        int mantenimiento = ctx.mantenimiento().programar(bien, TipoMantenimiento.PREVENTIVO,
                "Limpieza y calibracion", "Proveedor local", new BigDecimal("25.00"),
                LocalDate.now().plusDays(2));

        assertEquals(EstadoBien.EN_MANTENIMIENTO, ctx.bienes().buscar(bien).estado());
        ctx.mantenimiento().iniciar(mantenimiento);
        assertEquals(EstadoMantenimiento.EN_PROCESO, ctx.mantenimiento().porBien(bien).get(0).estado());

        ctx.mantenimiento().finalizar(mantenimiento, LocalDate.now(), "Equipo operativo",
                new BigDecimal("30.00"), CondicionFisica.BUENO);

        assertEquals(EstadoMantenimiento.FINALIZADO, ctx.mantenimiento().porBien(bien).get(0).estado());
        assertEquals(CondicionFisica.BUENO, ctx.bienes().buscar(bien).condicionFisica());
        assertTrue(ctx.movimientos().porBien(bien).stream()
                .anyMatch(m -> m.tipo() == TipoMovimiento.MANTENIMIENTO));
    }

    @Test
    void registraInspeccionesYProgramaLaSiguiente() {
        int bien = crearBien("Equipo a inspeccionar");
        int inspeccion = ctx.inspecciones().registrar(bien, LocalDate.now(), "Inspector de Bienes",
                CondicionFisica.BUENO, "Sin hallazgos", ResultadoInspeccion.CONFORME,
                LocalDate.now().plusMonths(6));

        assertTrue(inspeccion > 0);
        assertEquals(1, ctx.inspecciones().porBien(bien).size());
        assertTrue(ctx.movimientos().porBien(bien).stream()
                .anyMatch(m -> m.tipo() == TipoMovimiento.INSPECCION));
    }

    @Test
    void laDesincorporacionExigeExpedienteYNoBorraElBien() {
        int bien = crearBien("Bien a desincorporar");
        String codigo = ctx.bienes().buscar(bien).codigoPatrimonial();

        int solicitud = ctx.desincorporaciones().solicitar(bien, MotivoDesincorporacion.OBSOLESCENCIA,
                "Equipo sin repuestos disponibles");
        ctx.desincorporaciones().revisar(solicitud, "Revisado por el area de Bienes");
        ctx.desincorporaciones().aprobar(solicitud, "Autorizado segun procedimiento interno");
        ctx.desincorporaciones().ejecutar(solicitud, "Ejecutado con acta y soportes");

        assertEquals(EstadoBien.DESINCORPORADO, ctx.bienes().buscar(bien).estado());
        assertEquals(1, ctx.desincorporaciones().porBien(bien).size());
        assertThrows(ValidacionException.class, () -> ctx.bienes().guardar(com.ven911.sigep.domain.Bien.nuevo()
                .codigoPatrimonial(codigo)
                .nombre("Codigo reciclado")
                .categoriaId(ctx.bienes().buscar(bien).categoriaId())
                .fechaIngreso(LocalDate.now())
                .build(), null));
    }

    @Test
    void elAsistenteNoPuedeCerrarExpedientes() {
        int bien = crearBien("Bien con expediente");
        int expediente = ctx.expedientes().abrir(bien, TipoExpediente.GENERAL,
                "Expediente de prueba", "Documento preparado por el area");
        ctx.usuarios().crear("asistente3", "Asistente de Bienes", Rol.ASISTENTE,
                "Asistente911*", "Asistente911*");
        ctx.autenticacion().cerrarSesion();
        ctx.autenticacion().iniciarSesion("asistente3", "Asistente911*");

        assertThrows(PermisoDenegadoException.class,
                () -> ctx.expedientes().cambiarEstado(expediente, EstadoExpediente.CERRADO, "Cierre no autorizado"));
    }

    @Test
    void elAsistentePuedeSolicitarPeroNoAutorizarDesincorporaciones() {
        int bien = crearBien("Bien con solicitud del asistente");
        ctx.usuarios().crear("asistente2", "Asistente de Bienes", Rol.ASISTENTE,
                "Asistente911*", "Asistente911*");
        ctx.autenticacion().cerrarSesion();
        ctx.autenticacion().iniciarSesion("asistente2", "Asistente911*");

        int solicitud = ctx.desincorporaciones().solicitar(bien, MotivoDesincorporacion.DETERIORO,
                "Solicitud preparada para revision");
        assertTrue(solicitud > 0);
        assertThrows(PermisoDenegadoException.class,
                () -> ctx.desincorporaciones().aprobar(solicitud, "No autorizado"));
        assertEquals(EstadoBien.ACTIVO, ctx.bienes().buscar(bien).estado());
    }
}
