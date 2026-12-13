package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Documento;
import com.ven911.sigep.domain.EstadoExpediente;
import com.ven911.sigep.domain.Expediente;
import com.ven911.sigep.domain.TipoDocumento;
import com.ven911.sigep.domain.TipoExpediente;
import com.ven911.sigep.repository.FiltroBien;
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
import com.ven911.sigep.ui.components.Scroll;
import com.ven911.sigep.ui.components.Seccion;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Fechas;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.Arrays;
import java.util.List;

/** Expedientes y documentos administrativos. */
public final class PanelExpedientes extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(22);
    private final Campos.Selector<EstadoExpediente> estado = Campos.selectorOpcional(
            Arrays.asList(EstadoExpediente.values()), EstadoExpediente::etiqueta, "Todos los estados");
    private final Campos.Selector<TipoExpediente> tipo = Campos.selectorOpcional(
            Arrays.asList(TipoExpediente.values()), TipoExpediente::etiqueta, "Todos los tipos");
    private final ListaTarjetas<Expediente> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelExpedientes(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.contexto = contexto;
        setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        barra.add(estado);
        barra.add(tipo);
        if (SesionActual.actual().puede(Permiso.EXPEDIENTES_GESTIONAR)) {
            barra.add(Botones.primario("Abrir expediente", Icono.Tipo.MAS, this::nuevo));
        }
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        Paginas.conectarBusqueda(buscar, this::recargar);
        estado.addActionListener(e -> recargar());
        tipo.addActionListener(e -> recargar());
        recargar();
    }

    @Override
    public void recargar() {
        lista.mostrar(contexto.expedientes().listar(estado.valor(), tipo.valor(), null, Campos.texto(buscar)));
    }

    private Tarjeta tarjeta(Expediente expediente) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(expediente.codigo() + " · " + expediente.asunto());
        titulo.setFont(Tema.fuente(Font.BOLD, 13));
        titulo.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel(expediente.tipo().etiqueta()
                + (expediente.bienCodigo() == null ? "" : " · Bien " + expediente.bienCodigo())
                + " · Apertura " + Fechas.visual(expediente.fechaApertura()));
        detalle.setFont(Tema.fuente(Font.PLAIN, 10));
        detalle.setForeground(Tema.SUAVE);
        JLabel descripcion = new JLabel(expediente.descripcion() == null ? "Sin descripcion"
                : expediente.descripcion());
        descripcion.setFont(Tema.fuente(Font.PLAIN, 10));
        descripcion.setForeground(Tema.SUAVE);
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(2));
        centro.add(detalle);
        centro.add(descripcion);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(Paginas.estado(expediente.estado().name(), expediente.estado().etiqueta()));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        acciones.add(Botones.pequeno("Abrir", Icono.Tipo.DOCUMENTO, () -> detalle(expediente)));
        if (SesionActual.actual().puede(Permiso.EXPEDIENTES_CERRAR)
                && expediente.estado() != EstadoExpediente.CERRADO
                && expediente.estado() != EstadoExpediente.ARCHIVADO) {
            acciones.add(Botones.pequeno("Estado", Icono.Tipo.EDITAR, () -> cambiarEstado(expediente)));
        }
        derecha.add(acciones);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
        return tarjeta;
    }

    private void nuevo() {
        List<Bien> bienes = contexto.bienes().buscar(FiltroBien.vacio());
        Campos.Selector<TipoExpediente> tipoExpediente = Campos.selector(Arrays.asList(TipoExpediente.values()),
                TipoExpediente::etiqueta);
        Campos.Selector<Bien> bien = Campos.selectorOpcional(bienes,
                b -> b.codigoPatrimonial() + " · " + b.nombre(), "Sin bien asociado");
        JTextField asunto = Campos.texto("Asunto del expediente", 24);
        JTextField descripcion = Campos.texto("Descripcion", 24);

        Formulario formulario = new Formulario();
        formulario.campo("Tipo", tipoExpediente);
        formulario.campo("Bien asociado", bien);
        formulario.campoAncho("Asunto", asunto);
        formulario.campoAncho("Descripcion", descripcion);

        Dialogo.formulario(this, "Abrir expediente", "Actuacion administrativa documentada", formulario, () -> {
            contexto.expedientes().abrir(bien.valor() == null ? null : bien.valor().id(), tipoExpediente.valor(),
                    Campos.texto(asunto), Campos.texto(descripcion));
            recargar();
            return true;
        });
    }

    private void detalle(Expediente expediente) {
        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        Seccion datos = new Seccion("Datos del expediente", expediente.codigo());
        datos.agregar(Paginas.dato("Tipo", expediente.tipo().etiqueta()));
        datos.agregar(Paginas.dato("Estado", expediente.estado().etiqueta()));
        datos.agregar(Paginas.dato("Bien", expediente.bienCodigo() == null ? "Sin bien asociado"
                : expediente.bienCodigo()));
        datos.agregar(Paginas.dato("Apertura", Fechas.visual(expediente.fechaApertura())));
        datos.agregar(Paginas.dato("Cierre", Fechas.visual(expediente.fechaCierre())));
        datos.agregar(Paginas.dato("Asunto", expediente.asunto()));
        datos.agregar(Paginas.dato("Descripcion", expediente.descripcion()));
        contenido.add(datos);
        contenido.add(Box.createVerticalStrut(12));

        Seccion documentos = new Seccion("Documentos adjuntos", "Soportes del expediente");
        JPanel listaDocumentos = new JPanel();
        listaDocumentos.setOpaque(false);
        listaDocumentos.setLayout(new BoxLayout(listaDocumentos, BoxLayout.Y_AXIS));
        documentos.agregar(listaDocumentos);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        acciones.setOpaque(false);
        if (SesionActual.actual().puede(Permiso.DOCUMENTOS_GESTIONAR)) {
            acciones.add(Botones.secundario("Adjuntar documento", Icono.Tipo.MAS,
                    () -> adjuntar(expediente, listaDocumentos)));
        }
        documentos.agregar(acciones);
        contenido.add(documentos);

        cargarDocumentos(expediente, listaDocumentos);
        Dialogo.detalle(this, "Expediente " + expediente.codigo(), expediente.asunto(), Scroll.vertical(contenido));
    }

    private void cargarDocumentos(Expediente expediente, JPanel contenedor) {
        contenedor.removeAll();
        List<Documento> documentos = contexto.documentos().porExpediente(expediente.id());
        if (documentos.isEmpty()) {
            contenedor.add(Paginas.etiqueta("Sin documentos adjuntos"));
        } else {
            for (Documento documento : documentos) {
                JPanel fila = new JPanel(new BorderLayout(8, 0));
                fila.setOpaque(false);
                JLabel nombre = new JLabel(documento.nombre() + " · " + documento.tipo().etiqueta());
                nombre.setFont(Tema.fuente(Font.PLAIN, 11));
                fila.add(nombre, BorderLayout.CENTER);
                JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
                botones.setOpaque(false);
                botones.add(Botones.pequeno("Abrir", Icono.Tipo.DOCUMENTO,
                        () -> contexto.documentos().abrir(documento)));
                if (SesionActual.actual().puede(Permiso.DOCUMENTOS_ELIMINAR)) {
                    botones.add(Botones.pequeno("Eliminar", Icono.Tipo.ELIMINAR, () -> {
                        if (Errores.confirmar(this, "¿Eliminar el documento " + documento.nombre() + "?",
                                "Eliminar documento")) {
                            try {
                                contexto.documentos().eliminar(documento.id());
                                cargarDocumentos(expediente, contenedor);
                            } catch (RuntimeException e) {
                                Errores.mostrar(this, e);
                            }
                        }
                    }));
                }
                fila.add(botones, BorderLayout.EAST);
                contenedor.add(fila);
                contenedor.add(Box.createVerticalStrut(4));
            }
        }
        contenedor.revalidate();
        contenedor.repaint();
    }

    private void adjuntar(Expediente expediente, JPanel contenedor) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccione el documento");
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        Campos.Selector<TipoDocumento> tipoDocumento = Campos.selector(Arrays.asList(TipoDocumento.values()),
                TipoDocumento::etiqueta);
        JTextField descripcion = Campos.texto("Descripcion del documento", 24);
        Formulario formulario = new Formulario();
        formulario.campo("Tipo de documento", tipoDocumento);
        formulario.campoAncho("Descripcion", descripcion);
        Dialogo.formulario(this, "Adjuntar documento", archivo.getName(), formulario, () -> {
            contexto.documentos().adjuntar(archivo.toPath(), null, expediente.id(), tipoDocumento.valor(),
                    Campos.texto(descripcion));
            cargarDocumentos(expediente, contenedor);
            return true;
        });
    }

    private void cambiarEstado(Expediente expediente) {
        Campos.Selector<EstadoExpediente> nuevo = Campos.selector(Arrays.asList(EstadoExpediente.values()),
                EstadoExpediente::etiqueta);
        nuevo.seleccionar(expediente.estado());
        JTextField descripcion = Campos.texto("Detalle del cambio", 24);
        Formulario formulario = new Formulario();
        formulario.campo("Nuevo estado", nuevo);
        formulario.campoAncho("Detalle", descripcion);
        Dialogo.formulario(this, "Cambiar estado del expediente", expediente.codigo(), formulario, () -> {
            contexto.expedientes().cambiarEstado(expediente.id(), nuevo.valor(), Campos.texto(descripcion));
            recargar();
            return true;
        });
    }
}
