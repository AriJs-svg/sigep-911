package com.ven911.sigep.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.ven911.sigep.config.AppConfig;
import com.ven911.sigep.domain.Asignacion;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Categoria;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.Inspeccion;
import com.ven911.sigep.domain.Mantenimiento;
import com.ven911.sigep.domain.Movimiento;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.reports.FormatoReporte;
import com.ven911.sigep.repository.AsignacionRepositorio;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.CategoriaRepositorio;
import com.ven911.sigep.repository.FiltroBien;
import com.ven911.sigep.repository.InspeccionRepositorio;
import com.ven911.sigep.repository.MantenimientoRepositorio;
import com.ven911.sigep.repository.MovimientoRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Dinero;
import com.ven911.sigep.util.Fechas;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class ServicioReportes extends ServicioBase {

    private static final DateTimeFormatter SELLO = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final AppConfig config;
    private final ServicioConfiguracion configuracion;
    private final BienRepositorio bienes;
    private final MovimientoRepositorio movimientos;
    private final AsignacionRepositorio asignaciones;
    private final MantenimientoRepositorio mantenimientos;
    private final InspeccionRepositorio inspecciones;
    private final CategoriaRepositorio categorias;

    public ServicioReportes(AppConfig config, ServicioConfiguracion configuracion, BienRepositorio bienes,
                            MovimientoRepositorio movimientos, AsignacionRepositorio asignaciones,
                            MantenimientoRepositorio mantenimientos, InspeccionRepositorio inspecciones,
                            CategoriaRepositorio categorias, ServicioAuditoria auditoria) {
        super(auditoria);
        this.config = config;
        this.configuracion = configuracion;
        this.bienes = bienes;
        this.movimientos = movimientos;
        this.asignaciones = asignaciones;
        this.mantenimientos = mantenimientos;
        this.inspecciones = inspecciones;
        this.categorias = categorias;
    }

    public Path inventario(FiltroBien filtro, FormatoReporte formato) {
        exigir(Permiso.REPORTES_EXPORTAR);
        List<Bien> datos = bienes.buscar(filtro);
        List<String> columnas = List.of("Codigo", "Bien", "Categoria", "Estado", "Ubicacion", "Responsable de uso",
                "Valor");
        List<List<String>> filas = new ArrayList<>();
        for (Bien b : datos) {
            filas.add(List.of(b.codigoPatrimonial(), b.nombre(), b.categoriaNombre(),
                    b.estado().etiqueta(), valor(b.ubicacionNombre()),
                    valor(b.responsableUsoNombre()), Dinero.formatear(b.valorAdquisicion(), b.moneda())));
        }
        return generar("Inventario de bienes", "Total de bienes: " + datos.size(), columnas, filas, formato,
                "inventario");
    }

    public Path movimientos(LocalDate desde, LocalDate hasta, FormatoReporte formato) {
        exigir(Permiso.REPORTES_EXPORTAR);
        List<Movimiento> datos = movimientos.listar(null, null, desde, hasta, null);
        List<String> columnas = List.of("Fecha", "Codigo", "Bien", "Tipo", "Origen", "Destino", "Motivo", "Usuario");
        List<List<String>> filas = new ArrayList<>();
        for (Movimiento m : datos) {
            filas.add(List.of(Fechas.visual(m.fecha()), m.bienCodigo(), m.bienNombre(), m.tipo().etiqueta(),
                    valor(m.ubicacionOrigen()), valor(m.ubicacionDestino()), m.motivo(), m.usuario()));
        }
        return generar("Movimientos de bienes", "Periodo: " + periodo(desde, hasta), columnas, filas, formato,
                "movimientos");
    }

    public Path asignaciones(FormatoReporte formato) {
        exigir(Permiso.REPORTES_EXPORTAR);
        List<Asignacion> datos = asignaciones.listar(null, null, null);
        List<String> columnas = List.of("Entrega", "Codigo", "Bien", "Persona", "Tipo", "Estado", "Acta");
        List<List<String>> filas = new ArrayList<>();
        for (Asignacion a : datos) {
            filas.add(List.of(Fechas.visual(a.fechaEntrega()), a.bienCodigo(), a.bienNombre(), a.personaNombre(),
                    a.tipo().etiqueta(), a.estado().etiqueta(), valor(a.actaNumero())));
        }
        return generar("Asignaciones y actas de entrega", "Total de registros: " + datos.size(), columnas, filas,
                formato, "asignaciones");
    }

    public Path mantenimiento(FormatoReporte formato) {
        exigir(Permiso.REPORTES_EXPORTAR);
        List<Mantenimiento> datos = mantenimientos.listar(null, null, null, null);
        List<String> columnas = List.of("Programado", "Codigo", "Bien", "Tipo", "Estado", "Costo", "Proveedor");
        List<List<String>> filas = new ArrayList<>();
        for (Mantenimiento m : datos) {
            filas.add(List.of(Fechas.visual(m.fechaProgramada()), m.bienCodigo(), m.bienNombre(),
                    m.tipo().etiqueta(), m.estado().etiqueta(), Dinero.formatear(m.costo()), valor(m.proveedor())));
        }
        return generar("Mantenimiento preventivo y correctivo", "Total de registros: " + datos.size(), columnas,
                filas, formato, "mantenimiento");
    }

    public Path inspecciones(FormatoReporte formato) {
        exigir(Permiso.REPORTES_EXPORTAR);
        List<Inspeccion> datos = inspecciones.listar(null, null, null);
        List<String> columnas = List.of("Fecha", "Codigo", "Bien", "Inspector", "Resultado", "Proxima");
        List<List<String>> filas = new ArrayList<>();
        for (Inspeccion i : datos) {
            filas.add(List.of(Fechas.visual(i.fecha()), i.bienCodigo(), i.bienNombre(), i.inspector(),
                    i.resultado().etiqueta(), i.proximaFecha() == null ? "-" : Fechas.visual(i.proximaFecha())));
        }
        return generar("Inspecciones y fiscalizacion", "Total de registros: " + datos.size(), columnas, filas,
                formato, "inspecciones");
    }

    public Path catalogo(FormatoReporte formato) {
        exigir(Permiso.REPORTES_EXPORTAR);
        List<Categoria> datos = categorias.listar();
        List<String> columnas = List.of("Codigo", "Categoria", "Categoria padre", "Vida util (meses)",
                "Descripcion", "Estado");
        List<List<String>> filas = new ArrayList<>();
        for (Categoria categoria : datos) {
            filas.add(List.of(categoria.codigo(), categoria.nombre(), valor(categoria.padreNombre()),
                    categoria.vidaUtilMeses() == null ? "-" : String.valueOf(categoria.vidaUtilMeses()),
                    valor(categoria.descripcion()), categoria.activo() ? "Activa" : "Inactiva"));
        }
        return generar("Catalogo y clasificacion de bienes", "Total de categorias: " + datos.size(),
                columnas, filas, formato, "catalogo");
    }

    public Path inventarioTrimestral(int anio, int trimestre, FormatoReporte formato) {
        exigir(Permiso.REPORTES_EXPORTAR);
        if (trimestre < 1 || trimestre > 4) {
            throw new ValidacionException("trimestre", "El trimestre debe estar entre 1 y 4");
        }
        LocalDate desde = Fechas.inicioTrimestre(anio, trimestre);
        LocalDate hasta = Fechas.finTrimestre(anio, trimestre);
        List<Bien> todos = bienes.buscar(FiltroBien.vacio().conDesincorporados(true));
        long activos = todos.stream().filter(b -> b.estado() == EstadoBien.ACTIVO).count();
        long asignados = todos.stream().filter(b -> b.estado() == EstadoBien.ASIGNADO).count();
        long mantenimiento = todos.stream().filter(b -> b.estado() == EstadoBien.EN_MANTENIMIENTO).count();
        long prestamos = todos.stream().filter(b -> b.estado() == EstadoBien.EN_PRESTAMO).count();
        long desincorporados = todos.stream().filter(b -> b.estado() == EstadoBien.DESINCORPORADO).count();
        BigDecimal valorTotal = todos.stream()
                .filter(b -> b.estado() != EstadoBien.DESINCORPORADO)
                .map(Bien::valorAdquisicion).reduce(BigDecimal.ZERO, BigDecimal::add);
        long movimientosPeriodo = movimientos.listar(null, null, desde, hasta, null).size();
        long inspeccionesPeriodo = inspecciones.listar(null, null, null).stream()
                .filter(i -> !i.fecha().isBefore(desde) && !i.fecha().isAfter(hasta)).count();
        long mantenimientosPeriodo = mantenimientos.listar(null, null, null, null).stream()
                .filter(m -> m.fechaProgramada() != null && !m.fechaProgramada().isBefore(desde)
                        && !m.fechaProgramada().isAfter(hasta)).count();

        List<String> columnas = List.of("Indicador", "Valor");
        List<List<String>> filas = List.of(
                List.of("Periodo", "T" + trimestre + " " + anio + " (" + Fechas.visual(desde) + " - "
                        + Fechas.visual(hasta) + ")"),
                List.of("Total de bienes registrados", String.valueOf(todos.size())),
                List.of("Bienes activos", String.valueOf(activos)),
                List.of("Bienes asignados", String.valueOf(asignados)),
                List.of("Bienes en mantenimiento", String.valueOf(mantenimiento)),
                List.of("Bienes en prestamo o comodato", String.valueOf(prestamos)),
                List.of("Bienes desincorporados", String.valueOf(desincorporados)),
                List.of("Valor total (bienes no desincorporados)", Dinero.formatear(valorTotal)),
                List.of("Movimientos del trimestre", String.valueOf(movimientosPeriodo)),
                List.of("Inspecciones del trimestre", String.valueOf(inspeccionesPeriodo)),
                List.of("Mantenimientos programados en el trimestre", String.valueOf(mantenimientosPeriodo)));
        return generar("Inventario trimestral", "Reporte de gestion del periodo", columnas, filas, formato,
                "inventario-trimestral-T" + trimestre + "-" + anio);
    }

    private Path generar(String titulo, String subtitulo, List<String> columnas, List<List<String>> filas,
                         FormatoReporte formato, String nombreBase) {
        if (formato == null) {
            throw new ValidacionException("formato", "Debe seleccionar el formato del reporte");
        }
        try {
            Files.createDirectories(config.reportesDir());
            Path destino = config.reportesDir()
                    .resolve(nombreBase + "-" + LocalDateTime.now().format(SELLO) + "." + formato.extension());
            if (formato == FormatoReporte.PDF) {
                escribirPdf(destino, titulo, subtitulo, columnas, filas);
            } else {
                escribirExcel(destino, titulo, columnas, filas);
            }
            auditar("EXPORTAR_REPORTE", "reporte", null, titulo + " · " + destino.getFileName());
            return destino;
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo generar el reporte", e);
        }
    }

    private void escribirPdf(Path destino, String titulo, String subtitulo, List<String> columnas,
                             List<List<String>> filas) throws IOException {
        Document documento = new Document(PageSize.A4.rotate(), 36, 36, 42, 36);
        try (OutputStream salida = Files.newOutputStream(destino)) {
            PdfWriter.getInstance(documento, salida);
            documento.open();
            try {
                Font tituloFuente = new Font(Font.HELVETICA, 16, Font.BOLD);
                Font subtituloFuente = new Font(Font.HELVETICA, 10, Font.NORMAL, java.awt.Color.DARK_GRAY);
                Paragraph encabezado = new Paragraph(configuracion.nombreInstitucion(), tituloFuente);
                encabezado.setAlignment(Element.ALIGN_CENTER);
                documento.add(encabezado);

                Paragraph nombreReporte = new Paragraph(titulo, new Font(Font.HELVETICA, 13, Font.BOLD));
                nombreReporte.setAlignment(Element.ALIGN_CENTER);
                nombreReporte.setSpacingBefore(8);
                documento.add(nombreReporte);

                Paragraph detalle = new Paragraph(subtitulo + " · Generado el "
                        + Fechas.visual(LocalDateTime.now()) + " por " + usuarioActual().nombreCompleto(),
                        subtituloFuente);
                detalle.setAlignment(Element.ALIGN_CENTER);
                detalle.setSpacingAfter(14);
                documento.add(detalle);

                PdfPTable tabla = new PdfPTable(columnas.size());
                tabla.setWidthPercentage(100);
                Font celdaFuente = new Font(Font.HELVETICA, 8);
                Font cabeceraFuente = new Font(Font.HELVETICA, 8, Font.BOLD, java.awt.Color.WHITE);
                for (String columna : columnas) {
                    PdfPCell celda = new PdfPCell(new Phrase(columna, cabeceraFuente));
                    celda.setBackgroundColor(new java.awt.Color(21, 101, 132));
                    celda.setPadding(5);
                    tabla.addCell(celda);
                }
                for (List<String> fila : filas) {
                    for (String valor : fila) {
                        PdfPCell celda = new PdfPCell(new Phrase(valor == null ? "-" : valor, celdaFuente));
                        celda.setPadding(4);
                        tabla.addCell(celda);
                    }
                }
                documento.add(tabla);

                Paragraph pie = new Paragraph("Documento de gestion interna. No sustituye los sistemas oficiales"
                        + " de registro patrimonial ni los procedimientos de autorizacion de SUDEBIP.",
                        new Font(Font.HELVETICA, 7, Font.ITALIC, java.awt.Color.GRAY));
                pie.setSpacingBefore(12);
                documento.add(pie);
            } finally {
                documento.close();
            }
        }
    }

    private void escribirExcel(Path destino, String titulo, List<String> columnas, List<List<String>> filas)
            throws IOException {
        try (XSSFWorkbook libro = new XSSFWorkbook()) {
            Sheet hoja = libro.createSheet("Reporte");
            CellStyle cabecera = libro.createCellStyle();
            org.apache.poi.ss.usermodel.Font fuente = libro.createFont();
            fuente.setBold(true);
            fuente.setColor(IndexedColors.WHITE.getIndex());
            cabecera.setFont(fuente);
            cabecera.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
            cabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cabecera.setBorderBottom(BorderStyle.THIN);

            Row filaTitulo = hoja.createRow(0);
            Cell celdaTitulo = filaTitulo.createCell(0);
            celdaTitulo.setCellValue(titulo);
            Row filaMeta = hoja.createRow(1);
            filaMeta.createCell(0).setCellValue(configuracion.nombreInstitucion() + " · "
                    + Fechas.visual(LocalDateTime.now()));

            Row filaCabecera = hoja.createRow(3);
            for (int i = 0; i < columnas.size(); i++) {
                Cell celda = filaCabecera.createCell(i);
                celda.setCellValue(columnas.get(i));
                celda.setCellStyle(cabecera);
            }
            int numeroFila = 4;
            for (List<String> fila : filas) {
                Row r = hoja.createRow(numeroFila++);
                for (int i = 0; i < fila.size(); i++) {
                    r.createCell(i).setCellValue(fila.get(i) == null ? "-" : fila.get(i));
                }
            }
            for (int i = 0; i < columnas.size(); i++) {
                hoja.autoSizeColumn(i);
                if (hoja.getColumnWidth(i) > 12000) {
                    hoja.setColumnWidth(i, 12000);
                }
            }
            hoja.createFreezePane(0, 4);
            try (OutputStream salida = Files.newOutputStream(destino)) {
                libro.write(salida);
            }
        }
    }

    private static String valor(String texto) {
        return texto == null || texto.isBlank() ? "-" : texto;
    }

    private static String periodo(LocalDate desde, LocalDate hasta) {
        if (desde == null && hasta == null) {
            return "Completo";
        }
        return (desde == null ? "inicio" : Fechas.visual(desde)) + " - "
                + (hasta == null ? "hoy" : Fechas.visual(hasta));
    }
}
