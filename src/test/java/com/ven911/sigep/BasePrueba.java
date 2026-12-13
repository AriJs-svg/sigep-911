package com.ven911.sigep;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Categoria;
import com.ven911.sigep.domain.Departamento;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.Sede;
import com.ven911.sigep.domain.TipoResponsable;
import com.ven911.sigep.domain.Ubicacion;
import com.ven911.sigep.security.SesionActual;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

/** Base de las pruebas de integracion: base SQLite nueva por cada metodo. */
public abstract class BasePrueba {

    @TempDir
    protected Path temp;

    protected ContextoApp ctx;
    private Integer sedeId;
    private Integer departamentoId;
    private Integer ubicacionId;
    private Integer personaId;

    @BeforeEach
    void prepararContexto() {
        System.setProperty("sigep.home", temp.toString());
        ctx = ContextoApp.crear();
        ctx.iniciar();
        SesionActual.cerrar();
        ctx.autenticacion().iniciarSesion("admin", "Admin911*");
    }

    @AfterEach
    void cerrarContexto() {
        SesionActual.cerrar();
        System.clearProperty("sigep.home");
    }

    protected int crearSede() {
        if (sedeId == null) {
            sedeId = ctx.sedes().guardar(new Sede(0, "SED-01", "Sede Central", "Direccion institucional",
                    "0251-555-0101", true));
        }
        return sedeId;
    }

    protected int crearDepartamento(int sedeId) {
        if (departamentoId == null) {
            departamentoId = ctx.departamentos().guardar(new Departamento(0, sedeId, null, "DEP-01",
                    "Coordinacion de Bienes", "Gestion patrimonial", true));
        }
        return departamentoId;
    }

    protected int departamentoId() {
        return crearDepartamento(crearSede());
    }

    protected int crearUbicacion(int departamentoId, String codigo, String nombre) {
        return ctx.ubicaciones().guardar(new Ubicacion(0, departamentoId, null, null, codigo, nombre,
                "PB", "Area de prueba", true));
    }

    protected int crearPersona(String cedula, String nombres, String apellidos) {
        return ctx.personas().guardar(new Persona(0, cedula, nombres, apellidos, "Analista",
                "0414-555-0101", "persona@ven911.gob.ve", TipoResponsable.USO, true));
    }

    protected int ubicacionId() {
        if (ubicacionId == null) {
            ubicacionId = crearUbicacion(departamentoId(), "UBI-01", "Almacen general");
        }
        return ubicacionId;
    }

    protected int personaId() {
        if (personaId == null) {
            personaId = crearPersona("V-12345678", "Maria", "Rodriguez");
        }
        return personaId;
    }

    protected int crearBien(String nombre) {
        Categoria categoria = ctx.catalogos().activas().get(0);
        return ctx.bienes().guardar(Bien.nuevo()
                .codigoPatrimonial(ctx.bienes().sugerirCodigo())
                .nombre(nombre)
                .descripcion("Bien de prueba")
                .categoriaId(categoria.id())
                .categoriaNombre(categoria.nombre())
                .fechaIngreso(LocalDate.now().minusDays(10))
                .valorAdquisicion(new BigDecimal("450.00"))
                .ubicacionId(ubicacionId())
                .responsableUsoId(personaId())
                .build(), null);
    }
}
