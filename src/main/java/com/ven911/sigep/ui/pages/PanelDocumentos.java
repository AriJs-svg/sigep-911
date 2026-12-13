package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Documento;
import com.ven911.sigep.domain.Expediente;
import com.ven911.sigep.domain.TipoDocumento;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.Recargable;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Etiqueta;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.components.ListaTarjetas;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Fechas;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Arrays;
import java.util.List;

/** Documentos digitales asociados a bienes y expedientes. */
public final class PanelDocumentos extends JPanel implements Recargable {

    private final Navegador nav;
    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(24);
    private final Campos.Selector<TipoDocumento> tipo = Campos.selectorOpcional(
            Arrays.asList(TipoDocumento.values()), TipoDocumento::etiqueta, "Todos los tipos");
    private final ListaTarjetas<Documento> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelDocumentos(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.nav = nav;
        this.contexto = contexto;
        setOpaque(false);

        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        barra.add(tipo);
        barra.add(Botones.secundario("Limpiar", () -> {
            buscar.setText("");
            tipo.seleccionar(null);
            recargar();
        }));
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);

        Paginas.conectarBusqueda(buscar, this::recargar);
        tipo.addActionListener(e -> recargar());
        recargar();
    }

    @Override
    public void recargar() {
        List<Documento> documentos = contexto.documentos().listar(Campos.texto(buscar), tipo.valor());
        lista.mostrar(documentos);
    }

    private Tarjeta tarjeta(Documento documento) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        JLabel nombre = new JLabel(documento.nombre());
        nombre.setFont(Tema.fuente(Font.BOLD, 13));
        nombre.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel(documento.tipo().etiqueta() + " · " + documento.tamanoLegible()
                + " · " + Fechas.visual(documento.subidoEn()));
        detalle.setFont(Tema.fuente(Font.PLAIN, 10));
        detalle.setForeground(Tema.SUAVE);
        JLabel referencia = new JLabel(referencia(documento));
        referencia.setFont(Tema.fuente(Font.PLAIN, 10));
        referencia.setForeground(Tema.CIAN);
        centro.add(nombre);
        centro.add(Box.createVerticalStrut(2));
        centro.add(detalle);
        centro.add(referencia);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(Etiqueta.acento(documento.tipo().etiqueta()));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        acciones.add(Botones.pequeno("Abrir", Icono.Tipo.DOCUMENTO, () -> abrir(documento)));
        if (documento.bienId() != null) {
            acciones.add(Botones.pequeno("Ver bien", Icono.Tipo.CAJA,
                    () -> nav.abrirFicha(documento.bienId())));
        }
        derecha.add(acciones);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        return tarjeta;
    }

    private String referencia(Documento documento) {
        if (documento.bienId() != null) {
            Bien bien = contexto.bienes().buscar(documento.bienId());
            return "Bien " + bien.codigoPatrimonial() + " · " + bien.nombre();
        }
        if (documento.expedienteId() != null) {
            Expediente expediente = contexto.expedientes().buscar(documento.expedienteId());
            return "Expediente " + expediente.codigo() + " · " + expediente.asunto();
        }
        return "Sin referencia asociada";
    }

    private void abrir(Documento documento) {
        if (!contexto.documentos().abrir(documento)) {
            Errores.advertencia(this, "No se pudo abrir el archivo. Verifique que exista en la carpeta"
                    + " de documentos.", "Abrir documento");
        }
    }
}
