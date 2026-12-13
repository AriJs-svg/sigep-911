package com.ven911.sigep;

import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.service.ServicioBienes;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenciaTest extends BasePrueba {

    @Test
    void aplicaMigracionesYActivaClavesForaneas() throws Exception {
        assertEquals(2, ctx.migrador().versionActual());
        assertTrue(ctx.migrador().pendientes().isEmpty());

        List<String> tablas = new ArrayList<>();
        try (Connection c = ctx.baseDatos().abrir();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type='table' ORDER BY name")) {
            while (rs.next()) {
                tablas.add(rs.getString(1));
            }
        }
        assertTrue(tablas.containsAll(List.of("usuario", "persona", "sede", "departamento", "ubicacion",
                "categoria", "bien", "bien_codigo_historial", "asignacion", "movimiento", "mantenimiento",
                "inspeccion", "prestamo", "expediente", "documento", "desincorporacion", "auditoria",
                "configuracion", "esquema_version")));

        assertThrows(PersistenciaException.class, () -> ctx.baseDatos().ejecutar(
                "INSERT INTO departamento (sede_id, codigo, nombre, creado_en)"
                        + " VALUES (99999, 'X', 'Sede inexistente', '2026-01-01')"));
    }

    @Test
    void exigeCodigoPatrimonialDeNueveDigitosYNoLoRecicla() {
        assertThrows(ValidacionException.class, () -> ctx.bienes().guardar(Bien.nuevo()
                .codigoPatrimonial("123")
                .nombre("Codigo invalido")
                .categoriaId(ctx.catalogos().activas().get(0).id())
                .fechaIngreso(java.time.LocalDate.now())
                .build(), null));

        int id = crearBien("Computadora de prueba");
        Bien bien = ctx.bienes().buscar(id);
        assertTrue(bien.codigoPatrimonial().matches("\\d{9}"));

        assertThrows(ValidacionException.class, () -> ctx.bienes().guardar(Bien.nuevo()
                .codigoPatrimonial(bien.codigoPatrimonial())
                .nombre("Duplicado")
                .categoriaId(bien.categoriaId())
                .fechaIngreso(java.time.LocalDate.now())
                .build(), null));
    }

    @Test
    void conservaHistorialAlCambiarElCodigo() {
        int id = crearBien("Equipo con cambio de codigo");
        Bien original = ctx.bienes().buscar(id);

        assertThrows(ValidacionException.class, () -> ctx.bienes().guardar(
                original.comoBuilder().codigoPatrimonial("911999999").build(), null));

        ctx.bienes().guardar(original.comoBuilder().codigoPatrimonial("911999999").build(),
                "Correccion aprobada por el area de Bienes");

        Bien actualizado = ctx.bienes().buscar(id);
        assertEquals("911999999", actualizado.codigoPatrimonial());
        assertTrue(ctx.bienes().historialCodigos(id).size() >= 2);
        assertTrue(ctx.movimientos().porBien(id).stream()
                .anyMatch(m -> m.tipo() == TipoMovimiento.CAMBIO_CODIGO));
    }

    @Test
    void noPermiteEliminarBienesFisicamente() {
        assertThrows(NoSuchMethodException.class,
                () -> ServicioBienes.class.getDeclaredMethod("eliminar", int.class));
        assertThrows(NoSuchMethodException.class,
                () -> BienRepositorio.class.getDeclaredMethod("eliminar", int.class));

        int id = crearBien("Bien sin borrado fisico");
        assertEquals(EstadoBien.ACTIVO, ctx.bienes().buscar(id).estado());
        assertFalse(ctx.bienes().buscar(com.ven911.sigep.repository.FiltroBien.vacio()).isEmpty());
    }

    @Test
    void auditaLasOperacionesYNoPermiteEstadoDesincorporadoDirecto() {
        int id = crearBien("Bien auditado");
        assertTrue(ctx.auditoria().consultar("CREAR_BIEN", "bien", null, 20).stream()
                .anyMatch(a -> a.entidadId() != null && a.entidadId() == id));

        Bien bien = ctx.bienes().buscar(id);
        assertThrows(ValidacionException.class, () -> ctx.bienes().guardar(
                bien.comoBuilder().estado(EstadoBien.DESINCORPORADO).build(), null));
    }
}
