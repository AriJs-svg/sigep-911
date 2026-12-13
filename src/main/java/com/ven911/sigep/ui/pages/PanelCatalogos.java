package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Categoria;
import com.ven911.sigep.reports.FormatoReporte;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.Recargable;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Dialogo;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Etiqueta;
import com.ven911.sigep.ui.components.Formulario;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.components.ListaTarjetas;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Archivos;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/** Catalogo de categorias y clasificaciones. */
public final class PanelCatalogos extends JPanel implements Recargable {

    private final Navegador nav;
    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(24);
    private final ListaTarjetas<Categoria> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelCatalogos(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.nav = nav;
        this.contexto = contexto;
        setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        if (SesionActual.actual().puede(Permiso.CATALOGO_GESTIONAR)) {
            barra.add(Botones.primario("Nueva categoria", Icono.Tipo.MAS, () -> formulario(null)));
        }
        if (SesionActual.actual().puede(Permiso.REPORTES_EXPORTAR)) {
            barra.add(Botones.secundario("Exportar PDF", Icono.Tipo.DOCUMENTO, this::exportar));
        }
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        Paginas.conectarBusqueda(buscar, this::recargar);
        recargar();
    }

    @Override
    public void recargar() {
        String texto = Campos.texto(buscar).toLowerCase();
        List<Categoria> categorias = new ArrayList<>();
        for (Categoria categoria : contexto.catalogos().listar()) {
            if (texto.isEmpty() || categoria.nombre().toLowerCase().contains(texto)
                    || categoria.codigo().toLowerCase().contains(texto)) {
                categorias.add(categoria);
            }
        }
        lista.mostrar(categorias);
    }

    private Tarjeta tarjeta(Categoria categoria) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(categoria.nombre());
        nombre.setFont(Tema.fuente(Font.BOLD, 13));
        nombre.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel("Codigo " + categoria.codigo()
                + (categoria.padreNombre() == null ? "" : " · Depende de " + categoria.padreNombre())
                + (categoria.vidaUtilMeses() == null ? "" : " · Vida util " + categoria.vidaUtilMeses() + " meses"));
        detalle.setFont(Tema.fuente(Font.PLAIN, 10));
        detalle.setForeground(Tema.SUAVE);
        JLabel descripcion = new JLabel(categoria.descripcion() == null || categoria.descripcion().isBlank()
                ? "Sin descripcion" : categoria.descripcion());
        descripcion.setFont(Tema.fuente(Font.PLAIN, 10));
        descripcion.setForeground(Tema.SUAVE);
        centro.add(nombre);
        centro.add(Box.createVerticalStrut(2));
        centro.add(detalle);
        centro.add(descripcion);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        long bienes = contexto.catalogos().bienesEnCategoria(categoria.id());
        etiquetas.add(Etiqueta.acento(bienes + (bienes == 1 ? " bien" : " bienes")));
        etiquetas.add(categoria.activo() ? Etiqueta.exito("Activa") : Etiqueta.peligro("Inactiva"));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        if (SesionActual.actual().puede(Permiso.CATALOGO_GESTIONAR)) {
            acciones.add(Botones.pequeno("Editar", Icono.Tipo.EDITAR, () -> formulario(categoria)));
            if (categoria.activo()) {
                acciones.add(Botones.pequeno("Desactivar", Icono.Tipo.ELIMINAR, () -> desactivar(categoria)));
            }
        }
        derecha.add(acciones);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        return tarjeta;
    }

    private void exportar() {
        try {
            java.nio.file.Path archivo = contexto.reportes().catalogo(FormatoReporte.PDF);
            if (Errores.confirmar(this, "Catalogo exportado en:\n" + archivo
                    + "\n\n¿Desea abrirlo ahora?", "Catalogo exportado")) {
                Archivos.abrir(archivo);
            }
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void formulario(Categoria categoria) {
        boolean nueva = categoria == null;
        JTextField codigo = Campos.texto("COD-001", 12);
        JTextField nombre = Campos.texto("Nombre de la categoria", 20);
        JTextField vidaUtil = Campos.texto("Meses", 8);
        JTextField descripcion = Campos.texto("Descripcion", 24);
        List<Categoria> padres = contexto.catalogos().activas().stream()
                .filter(c -> nueva || c.id() != categoria.id()).toList();
        Campos.Selector<Categoria> padre = Campos.selectorOpcional(padres, Categoria::nombre,
                "Sin categoria padre");
        if (!nueva) {
            codigo.setText(categoria.codigo());
            nombre.setText(categoria.nombre());
            vidaUtil.setText(categoria.vidaUtilMeses() == null ? "" : String.valueOf(categoria.vidaUtilMeses()));
            descripcion.setText(categoria.descripcion());
            padre.seleccionar(categoria.padreId() == null ? null : padres.stream()
                    .filter(c -> c.id() == categoria.padreId()).findFirst().orElse(null));
        }

        Formulario formulario = new Formulario();
        formulario.seccion("Datos de la categoria");
        formulario.campo("Codigo", codigo);
        formulario.campo("Nombre", nombre);
        formulario.campo("Categoria padre", padre);
        formulario.campo("Vida util (meses)", vidaUtil);
        formulario.campoAncho("Descripcion", descripcion);
        formulario.nota("El catalogo organiza los bienes por categoria y subcategoria. No sustituye el"
                + " clasificador patrimonial oficial.");

        Dialogo.formulario(this, nueva ? "Nueva categoria" : "Editar categoria",
                "Clasificacion de bienes institucionales", formulario, () -> {
                    int meses = 0;
                    if (!Campos.texto(vidaUtil).isBlank()) {
                        try {
                            meses = Integer.parseInt(Campos.texto(vidaUtil));
                        } catch (NumberFormatException e) {
                            throw new com.ven911.sigep.exception.ValidacionException("vida util",
                                    "La vida util debe ser un numero entero de meses");
                        }
                    }
                    Categoria guardada = new Categoria(nueva ? 0 : categoria.id(), Campos.texto(codigo),
                            Campos.texto(nombre), padre.valor() == null ? null : padre.valor().id(), null,
                            meses == 0 ? null : meses, Campos.texto(descripcion), nueva || categoria.activo());
                    contexto.catalogos().guardar(guardada);
                    recargar();
                    return true;
                });
    }

    private void desactivar(Categoria categoria) {
        if (!Errores.confirmar(this, "¿Desea desactivar la categoria " + categoria.nombre() + "?",
                "Desactivar categoria")) {
            return;
        }
        try {
            contexto.catalogos().desactivar(categoria.id());
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }
}
