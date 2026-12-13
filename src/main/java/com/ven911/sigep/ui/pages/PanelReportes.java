package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.reports.FormatoReporte;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Archivos;
import com.ven911.sigep.util.Fechas;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/** Generacion de reportes e inventarios trimestrales. */
public final class PanelReportes extends JPanel {

    private final ContextoApp contexto;
    private final Seccion seccion;
    private final JPanel archivos = new JPanel();

    public enum Seccion {
        INVENTARIO,
        OPERACIONES,
        CONTROL,
        EXPORTACION
    }

    public PanelReportes(Navegador nav, ContextoApp contexto) {
        this(nav, contexto, Seccion.INVENTARIO);
    }

    public PanelReportes(Navegador nav, ContextoApp contexto, Seccion seccion) {
        super(new BorderLayout(0, 14));
        this.contexto = contexto;
        this.seccion = seccion;
        setOpaque(false);

        Tarjeta barra = Paginas.barra();
        barra.add(Paginas.etiqueta("Los reportes se guardan en " + contexto.config().reportesDir()));
        if (seccion == Seccion.EXPORTACION) {
            barra.add(Botones.secundario("Actualizar", Icono.Tipo.ACTUALIZAR, this::cargarArchivos));
        }
        barra.add(Botones.secundario("Abrir carpeta", Icono.Tipo.DOCUMENTO, this::abrirCarpeta));
        add(barra, BorderLayout.NORTH);

        if (seccion == Seccion.EXPORTACION) {
            add(crearExportacion(), BorderLayout.CENTER);
        } else {
            add(crearReportes(), BorderLayout.CENTER);
        }
    }

    private JComponent crearReportes() {
        List<Tarjeta> tarjetas = switch (seccion) {
            case INVENTARIO -> List.of(
                    reporte("Inventario general", "Listado completo de bienes con ubicacion, estado y valor.",
                            formato -> contexto.reportes().inventario(
                                    com.ven911.sigep.repository.FiltroBien.vacio(), formato)),
                    trimestral());
            case OPERACIONES -> List.of(
                    reporte("Movimientos", "Historial de traslados y cambios registrados.",
                            formato -> contexto.reportes().movimientos(null, null, formato)),
                    reporte("Asignaciones", "Entregas, actas y responsables vigentes.",
                            formato -> contexto.reportes().asignaciones(formato)));
            case CONTROL -> List.of(
                    reporte("Mantenimiento", "Mantenimientos preventivos y correctivos.",
                            formato -> contexto.reportes().mantenimiento(formato)),
                    reporte("Inspecciones", "Resultados de fiscalizacion y condicion fisica.",
                            formato -> contexto.reportes().inspecciones(formato)));
            case EXPORTACION -> List.of();
        };
        JPanel contenedor = new JPanel();
        contenedor.setOpaque(false);
        contenedor.setLayout(new BoxLayout(contenedor, BoxLayout.Y_AXIS));
        JPanel fila = new JPanel(new GridLayout(1, 2, 14, 14));
        fila.setOpaque(false);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));
        fila.setPreferredSize(new Dimension(800, 290));
        for (Tarjeta tarjeta : tarjetas) {
            fila.add(tarjeta);
        }
        contenedor.add(fila);
        contenedor.add(Box.createVerticalGlue());
        return com.ven911.sigep.ui.components.Scroll.vertical(contenedor);
    }

    private JComponent crearExportacion() {
        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        Tarjeta intro = new Tarjeta(new BorderLayout(0, 8));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Exportacion e impresion");
        titulo.setFont(Tema.fuente(Font.BOLD, 16));
        titulo.setForeground(Tema.TEXTO);
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(4));
        textos.add(Paginas.parrafo("Genere los reportes desde las secciones de inventario,"
                + " operaciones o control. Aqui puede abrir o imprimir los archivos generados.", 650, 34));
        intro.add(textos, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(Botones.secundario("Actualizar listado", Icono.Tipo.ACTUALIZAR, this::cargarArchivos));
        acciones.add(Botones.secundario("Abrir carpeta", Icono.Tipo.DOCUMENTO, this::abrirCarpeta));
        intro.add(acciones, BorderLayout.EAST);
        intro.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(intro);
        contenido.add(Box.createVerticalStrut(14));

        JLabel subtitulo = new JLabel("Archivos generados");
        subtitulo.setFont(Tema.fuente(Font.BOLD, 14));
        subtitulo.setForeground(Tema.TEXTO);
        subtitulo.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(subtitulo);
        contenido.add(Box.createVerticalStrut(8));
        archivos.setOpaque(false);
        archivos.setLayout(new BoxLayout(archivos, BoxLayout.Y_AXIS));
        archivos.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(archivos);
        contenido.add(Box.createVerticalStrut(16));
        cargarArchivos();
        return com.ven911.sigep.ui.components.Scroll.vertical(contenido);
    }

    private void cargarArchivos() {
        archivos.removeAll();
        try (var flujo = Files.list(contexto.config().reportesDir())) {
            List<Path> lista = flujo.filter(Files::isRegularFile)
                    .sorted(Comparator.comparingLong((Path p) -> p.toFile().lastModified()).reversed())
                    .toList();
            if (lista.isEmpty()) {
                archivos.add(Paginas.sinDatos("Aun no hay reportes generados"));
            } else {
                for (Path archivo : lista) {
                    archivos.add(tarjetaArchivo(archivo));
                    archivos.add(Box.createVerticalStrut(8));
                }
            }
        } catch (IOException e) {
            archivos.add(Paginas.sinDatos("No se pudo leer la carpeta de reportes"));
        }
        archivos.revalidate();
        archivos.repaint();
    }

    private Tarjeta tarjetaArchivo(Path archivo) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel datos = new JPanel();
        datos.setOpaque(false);
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(archivo.getFileName().toString());
        nombre.setFont(Tema.fuente(Font.BOLD, 12));
        nombre.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel(tamano(archivo) + " · "
                + Fechas.visual(LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(
                archivo.toFile().lastModified()), java.time.ZoneId.systemDefault())));
        detalle.setFont(Tema.fuente(Font.PLAIN, 10));
        detalle.setForeground(Tema.SUAVE);
        datos.add(nombre);
        datos.add(Box.createVerticalStrut(2));
        datos.add(detalle);
        tarjeta.add(datos, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        acciones.add(Botones.pequeno("Abrir", Icono.Tipo.DOCUMENTO, () -> Archivos.abrir(archivo)));
        acciones.add(Botones.pequeno("Imprimir", Icono.Tipo.DOCUMENTO, () -> imprimir(archivo)));
        tarjeta.add(acciones, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        return tarjeta;
    }

    private void imprimir(Path archivo) {
        try {
            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop().isSupported(Desktop.Action.PRINT)) {
                Errores.advertencia(this, "Este equipo no permite imprimir directamente desde la aplicacion."
                        + " Abra el archivo y utilice el dialogo de impresion del sistema.", "Imprimir reporte");
                return;
            }
            Desktop.getDesktop().print(archivo.toFile());
        } catch (Exception e) {
            Errores.mostrar(this, e);
        }
    }

    private static String tamano(Path archivo) {
        try {
            long bytes = Files.size(archivo);
            if (bytes < 1024) {
                return bytes + " B";
            }
            if (bytes < 1024 * 1024) {
                return String.format("%.1f KB", bytes / 1024.0);
            }
            return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        } catch (IOException e) {
            return "Tamano no disponible";
        }
    }

    private Tarjeta reporte(String titulo, String descripcion, Function<FormatoReporte, Path> generador) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 10));
        tarjeta.setPreferredSize(new Dimension(340, 210));

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(Tema.fuente(Font.BOLD, 15));
        tituloLabel.setForeground(Tema.TEXTO);
        tituloLabel.setAlignmentX(LEFT_ALIGNMENT);
        tituloLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        contenido.add(tituloLabel);
        contenido.add(Box.createVerticalStrut(4));

        javax.swing.JTextArea texto = Paginas.parrafo(descripcion, 290, 36);
        texto.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(texto);
        contenido.add(Box.createVerticalStrut(12));

        Campos.Selector<FormatoReporte> formato = Campos.selector(Arrays.asList(FormatoReporte.values()),
                FormatoReporte::etiqueta);
        formato.setAlignmentX(LEFT_ALIGNMENT);
        formato.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        contenido.add(formato);
        contenido.add(Box.createVerticalStrut(10));

        JButton generar = Botones.primario("Generar reporte", Icono.Tipo.GRAFICO,
                () -> generar(titulo, generador.apply(formato.valor())));
        generar.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(generar);
        tarjeta.add(contenido, BorderLayout.NORTH);
        return tarjeta;
    }

    private Tarjeta trimestral() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 10));
        tarjeta.setPreferredSize(new Dimension(340, 250));

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Inventario trimestral");
        titulo.setFont(Tema.fuente(Font.BOLD, 15));
        titulo.setForeground(Tema.TEXTO);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        titulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(4));

        javax.swing.JTextArea texto = Paginas.parrafo(
                "Resumen de gestion del periodo: altas, estados, valor y actividad.", 290, 32);
        texto.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(texto);
        contenido.add(Box.createVerticalStrut(10));

        JPanel periodo = new JPanel(new BorderLayout(8, 0));
        periodo.setOpaque(false);
        periodo.setAlignmentX(LEFT_ALIGNMENT);
        periodo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JTextField anio = Campos.texto("Año", 6);
        anio.setText(String.valueOf(LocalDate.now().getYear()));
        anio.setPreferredSize(new Dimension(80, 34));
        Campos.Selector<Integer> trimestre = Campos.selector(java.util.List.of(1, 2, 3, 4),
                t -> "Trimestre " + t);
        trimestre.seleccionar(trimestreActual());
        periodo.add(anio, BorderLayout.WEST);
        periodo.add(trimestre, BorderLayout.CENTER);
        contenido.add(periodo);
        contenido.add(Box.createVerticalStrut(8));

        Campos.Selector<FormatoReporte> formato = Campos.selector(Arrays.asList(FormatoReporte.values()),
                FormatoReporte::etiqueta);
        formato.setAlignmentX(LEFT_ALIGNMENT);
        formato.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        contenido.add(formato);
        contenido.add(Box.createVerticalStrut(10));

        JButton generar = Botones.primario("Generar reporte", Icono.Tipo.GRAFICO, () -> {
            try {
                int valorAnio = Integer.parseInt(Campos.texto(anio));
                Path archivo = contexto.reportes().inventarioTrimestral(valorAnio, trimestre.valor(),
                        formato.valor());
                preguntarAbrir(archivo);
            } catch (NumberFormatException e) {
                Errores.advertencia(this, "El año debe ser un numero de cuatro digitos.", "Datos invalidos");
            } catch (RuntimeException e) {
                Errores.mostrar(this, e);
            }
        });
        generar.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(generar);
        tarjeta.add(contenido, BorderLayout.NORTH);
        return tarjeta;
    }

    private void generar(String titulo, Path archivo) {
        try {
            preguntarAbrir(archivo);
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void preguntarAbrir(Path archivo) {
        if (Errores.confirmar(this, "Reporte generado en:\n" + archivo + "\n\n¿Desea abrirlo ahora?",
                "Reporte generado")) {
            Archivos.abrir(archivo);
        }
    }

    private void abrirCarpeta() {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(contexto.config().reportesDir().toFile());
            } else {
                Errores.advertencia(this, "El sistema no permite abrir carpetas automaticamente.",
                        "Abrir carpeta");
            }
        } catch (Exception e) {
            Errores.mostrar(this, e);
        }
    }

    private static int trimestreActual() {
        return (LocalDate.now().getMonthValue() - 1) / 3 + 1;
    }
}
