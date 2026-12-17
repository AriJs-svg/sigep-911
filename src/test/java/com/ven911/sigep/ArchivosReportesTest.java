package com.ven911.sigep;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.ven911.sigep.domain.Documento;
import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.domain.TipoDocumento;
import com.ven911.sigep.exception.PermisoDenegadoException;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.reports.FormatoReporte;
import com.ven911.sigep.repository.FiltroBien;
import com.ven911.sigep.security.SesionActual;

class ArchivosReportesTest extends BasePrueba {

    @Test
    void adjuntaDocumentosComoArchivosYRegistraSusMetadatos() throws Exception {
        int bien = crearBien("Bien con expediente documental");
        Path origen = temp.resolve("acta-de-entrega.txt");
        Files.writeString(origen, "Contenido del acta de entrega");

        int id = ctx.documentos().adjuntar(origen, bien, null, TipoDocumento.ACTA, "Acta de entrega");
        Documento documento = ctx.documentos().porBien(bien).get(0);

        assertEquals(id, documento.id());
        assertEquals("acta-de-entrega.txt", documento.nombre());
        assertEquals(TipoDocumento.ACTA, documento.tipo());
        assertTrue(documento.tamanoBytes() > 0);
        Path copia = ctx.documentos().rutaAbsoluta(documento);
        assertTrue(Files.exists(copia));
        assertTrue(copia.startsWith(ctx.config().documentosDir()));

        ctx.documentos().eliminar(id);
        assertFalse(Files.exists(copia));
        assertTrue(ctx.documentos().porBien(bien).isEmpty());
    }

        @Test
    void losSoportesDeUnaDesincorporacionNoSePuedenEliminar() throws Exception {
        int bien = crearBien("Bien con soportes de desincorporacion");
        Path origen = temp.resolve("acta-desincorporacion.txt");
        Files.writeString(origen, "Acta que debe conservarse");
        int documento = ctx.documentos().adjuntar(origen, bien, null, TipoDocumento.ACTA,
                "Acta de desincorporacion");
        Path copia = ctx.documentos().rutaAbsoluta(ctx.documentos().porBien(bien).get(0));

        int solicitud = ctx.desincorporaciones().solicitar(bien,
                com.ven911.sigep.domain.MotivoDesincorporacion.OBSOLESCENCIA,
                "Equipo sin repuestos disponibles");
        ctx.desincorporaciones().revisar(solicitud, "Revisado por el area de Bienes");
        ctx.desincorporaciones().aprobar(solicitud, "Autorizado segun procedimiento interno");
        ctx.desincorporaciones().ejecutar(solicitud, "Ejecutado con acta y soportes");

        assertThrows(ValidacionException.class, () -> ctx.documentos().eliminar(documento));
        assertTrue(Files.exists(copia));
        assertEquals(1, ctx.documentos().porBien(bien).size());
    }
    
    @Test
    void elAsistenteNoPuedeEliminarDocumentos() throws Exception {
        int bien = crearBien("Bien con documento protegido");
        Path origen = temp.resolve("soporte-protegido.txt");
        Files.writeString(origen, "No debe eliminarse por el asistente");
        int documento = ctx.documentos().adjuntar(origen, bien, null, TipoDocumento.ACTA, "Acta protegida");
        Path copia = ctx.documentos().rutaAbsoluta(ctx.documentos().porBien(bien).get(0));

        ctx.usuarios().crear("asistente", "Asistente de prueba", Rol.ASISTENTE, "Asistente911*", "Asistente911*");
        SesionActual.cerrar();
        ctx.autenticacion().iniciarSesion("asistente", "Asistente911*");

        assertThrows(PermisoDenegadoException.class, () -> ctx.documentos().eliminar(documento));
        assertTrue(Files.exists(copia));

        SesionActual.cerrar();
        ctx.autenticacion().iniciarSesion("admin", "Admin911*");
        ctx.documentos().eliminar(documento);
        assertFalse(Files.exists(copia));
    }

    @Test
    void listaDocumentosParaElModuloDocumentacionYExportaElCatalogo() throws Exception {
        int bien = crearBien("Bien para catalogo documental");
        Path origen = temp.resolve("manual-de-bien.txt");
        Files.writeString(origen, "Manual de operacion del bien");
        ctx.documentos().adjuntar(origen, bien, null, TipoDocumento.INFORME, "Manual del bien");

        assertFalse(ctx.documentos().listar(null, null).isEmpty());
        assertFalse(ctx.documentos().listar("manual", null).isEmpty());
        assertEquals(1, ctx.documentos().listar(null, TipoDocumento.INFORME).size());

        Path catalogo = ctx.reportes().catalogo(FormatoReporte.PDF);
        assertTrue(Files.isRegularFile(catalogo));
        assertTrue(Files.size(catalogo) > 500);
        assertTrue(catalogo.getFileName().toString().startsWith("catalogo-"));
    }

    @Test
    void creaYRestauraRespaldosDeLaBaseYLosDocumentos() throws Exception {
        int bienAntes = crearBien("Bien anterior al respaldo");
        Path origen = temp.resolve("soporte.txt");
        Files.writeString(origen, "Soporte que debe viajar en el respaldo");
        ctx.documentos().adjuntar(origen, bienAntes, null, TipoDocumento.INFORME, "Soporte");

        Path respaldo = ctx.respaldos().crear();
        assertTrue(Files.isRegularFile(respaldo));
        assertTrue(Files.size(respaldo) > 0);

        int bienDespues = crearBien("Bien posterior al respaldo");
        assertTrue(ctx.bienes().buscar(bienDespues).id() > 0);

        ctx.respaldos().restaurar(respaldo);

        assertEquals("Bien anterior al respaldo", ctx.bienes().buscar(bienAntes).nombre());
        assertThrows(ValidacionException.class, () -> ctx.bienes().buscar(bienDespues));
        assertFalse(ctx.documentos().porBien(bienAntes).isEmpty());
    }

    @Test
    void generaReportesPdfYExcelConDatosReales() {
        crearBien("Bien para reportes");

        Path pdf = ctx.reportes().inventario(FiltroBien.vacio(), FormatoReporte.PDF);
        Path excel = ctx.reportes().inventario(FiltroBien.vacio(), FormatoReporte.EXCEL);
        Path trimestral = ctx.reportes().inventarioTrimestral(LocalDate.now().getYear(),
                (LocalDate.now().getMonthValue() - 1) / 3 + 1, FormatoReporte.PDF);

        for (Path archivo : new Path[]{pdf, excel, trimestral}) {
            assertTrue(Files.isRegularFile(archivo), "No se genero " + archivo);
            try {
                assertTrue(Files.size(archivo) > 500, "El reporte " + archivo + " esta vacio");
            } catch (java.io.IOException e) {
                throw new AssertionError(e);
            }
            assertTrue(archivo.startsWith(ctx.config().reportesDir()));
        }
        assertTrue(pdf.getFileName().toString().endsWith(".pdf"));
        assertTrue(excel.getFileName().toString().endsWith(".xlsx"));
    }
}
