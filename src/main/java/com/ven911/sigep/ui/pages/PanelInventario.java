package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Categoria;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.Ubicacion;
import com.ven911.sigep.reports.FormatoReporte;
import com.ven911.sigep.repository.FiltroBien;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.Recargable;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.components.Scroll;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Archivos;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.List;

/** Inventario visual con buscador, filtros y tarjetas. */
public final class PanelInventario extends JPanel implements Recargable {

    private final Navegador nav;
    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(24);
    private final Campos.Selector<Categoria> categoria;
    private final Campos.Selector<EstadoBien> estado;
    private final Campos.Selector<Ubicacion> ubicacion;
    private final JPanel grilla = new JPanel();
    private final JLabel conteo = new JLabel(" ");

    public PanelInventario(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.nav = nav;
        this.contexto = contexto;
        setOpaque(false);

        categoria = Campos.selectorOpcional(contexto.catalogos().activas(), Categoria::nombre, "Todas las categorias");
        estado = Campos.selectorOpcional(Arrays.asList(EstadoBien.values()), EstadoBien::etiqueta,
                "Todos los estados");
        ubicacion = Campos.selectorOpcional(contexto.ubicaciones().activas(), Ubicacion::nombre,
                "Todas las ubicaciones");

        Tarjeta filtros = Paginas.barra();
        filtros.add(buscar);
        filtros.add(categoria);
        filtros.add(estado);
        filtros.add(ubicacion);
        filtros.add(Botones.secundario("Limpiar", () -> {
            buscar.setText("");
            categoria.seleccionar(null);
            estado.seleccionar(null);
            ubicacion.seleccionar(null);
            recargar();
        }));

        Tarjeta cabecera = new Tarjeta(new BorderLayout(12, 0));
        conteo.setFont(Tema.fuente(Font.BOLD, 12));
        conteo.setForeground(Tema.SUAVE);
        cabecera.add(conteo, BorderLayout.WEST);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        if (SesionActual.actual().puede(Permiso.REPORTES_EXPORTAR)) {
            acciones.add(Botones.secundario("Exportar PDF", Icono.Tipo.DOCUMENTO, this::exportar));
        }
        if (SesionActual.actual().puede(Permiso.BIENES_CREAR)) {
            acciones.add(Botones.primario("Nuevo bien", Icono.Tipo.MAS, () -> nav.mostrar("bien-nuevo")));
        }
        cabecera.add(acciones, BorderLayout.EAST);

        JPanel norte = new JPanel(new BorderLayout(0, 10));
        norte.setOpaque(false);
        norte.add(filtros, BorderLayout.NORTH);
        norte.add(cabecera, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        grilla.setOpaque(false);
        grilla.setLayout(new BoxLayout(grilla, BoxLayout.Y_AXIS));
        grilla.setBorder(BorderFactory.createEmptyBorder(4, 2, 20, 2));
        add(Scroll.vertical(grilla), BorderLayout.CENTER);

        Paginas.conectarBusqueda(buscar, this::recargar);
        categoria.addActionListener(e -> recargar());
        estado.addActionListener(e -> recargar());
        ubicacion.addActionListener(e -> recargar());
        recargar();
    }

    private FiltroBien filtro() {
        FiltroBien filtro = FiltroBien.vacio().conTexto(Campos.texto(buscar));
        Categoria cat = categoria.valor();
        if (cat != null) {
            filtro = filtro.conCategoria(cat.id());
        }
        EstadoBien est = estado.valor();
        if (est != null) {
            filtro = filtro.conEstado(est);
        }
        Ubicacion ubi = ubicacion.valor();
        if (ubi != null) {
            filtro = filtro.conUbicacion(ubi.id());
        }
        return filtro;
    }

    @Override
    public void recargar() {
        List<Bien> bienes = contexto.bienes().buscar(filtro());
        grilla.removeAll();
        if (bienes.isEmpty()) {
            grilla.add(Paginas.sinDatos("No se encontraron bienes con los filtros seleccionados"));
        } else {
            int columnas = 3;
            for (int i = 0; i < bienes.size(); i += columnas) {
                JPanel fila = new JPanel(new GridLayout(1, columnas, 14, 14));
                fila.setOpaque(false);
                fila.setAlignmentX(LEFT_ALIGNMENT);
                fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
                fila.setPreferredSize(new Dimension(900, 330));
                for (int j = i; j < Math.min(i + columnas, bienes.size()); j++) {
                    Bien bien = bienes.get(j);
                    fila.add(new TarjetaBien(bien, contexto.documentos().fotoPrincipal(bien),
                            () -> nav.abrirFicha(bien.id())));
                }
                grilla.add(fila);
                grilla.add(Box.createVerticalStrut(14));
            }
        }
        conteo.setText(bienes.size() + (bienes.size() == 1 ? " bien encontrado" : " bienes encontrados"));
        grilla.revalidate();
        grilla.repaint();
    }

    private void exportar() {
        try {
            java.nio.file.Path archivo = contexto.reportes().inventario(filtro(), FormatoReporte.PDF);
            if (Errores.confirmar(this, "Reporte generado en:\n" + archivo
                    + "\n\n¿Desea abrirlo ahora?", "Reporte generado")) {
                Archivos.abrir(archivo);
            }
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }
}
