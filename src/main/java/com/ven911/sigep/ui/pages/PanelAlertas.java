package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.ResumenDashboard;
import com.ven911.sigep.ui.Recargable;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Etiqueta;
import com.ven911.sigep.ui.components.ListaTarjetas;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/** Alertas operativas pendientes, sin duplicar el resumen retirado del inicio. */
public final class PanelAlertas extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final ListaTarjetas<ResumenDashboard.Alerta> lista = new ListaTarjetas<>(this::tarjeta);
    private final JLabel conteo = new JLabel(" ");

    public PanelAlertas(ContextoApp contexto) {
        super(new BorderLayout(0, 12));
        this.contexto = contexto;
        setOpaque(false);

        Tarjeta encabezado = new Tarjeta(new BorderLayout());
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Pendientes operativos");
        titulo.setFont(Tema.fuente(Font.BOLD, 16));
        titulo.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel("Inspecciones, mantenimientos, prestamos y desincorporaciones que requieren atencion.");
        detalle.setFont(Tema.fuente(Font.PLAIN, 11));
        detalle.setForeground(Tema.SUAVE);
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(4));
        textos.add(detalle);
        conteo.setFont(Tema.fuente(Font.BOLD, 12));
        conteo.setForeground(Tema.AZUL);
        encabezado.add(textos, BorderLayout.CENTER);
        encabezado.add(conteo, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
    }

    @Override
    public void recargar() {
        try {
            ResumenDashboard resumen = contexto.dashboard().resumen();
            conteo.setText(resumen.alertas().size() + " pendientes");
            lista.mostrar(resumen.alertas());
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private Tarjeta tarjeta(ResumenDashboard.Alerta alerta) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(14, 0));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel tipo = new JLabel(alerta.tipo());
        tipo.setFont(Tema.fuente(Font.BOLD, 9));
        tipo.setForeground(Tema.SUAVE);
        JLabel titulo = new JLabel("<html><div style='width:700px'>" + alerta.titulo() + "</div></html>");
        titulo.setFont(Tema.fuente(Font.BOLD, 13));
        titulo.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel("<html><div style='width:700px'>" + alerta.detalle() + "</div></html>");
        detalle.setFont(Tema.fuente(Font.PLAIN, 11));
        detalle.setForeground(Tema.SUAVE);
        textos.add(tipo);
        textos.add(Box.createVerticalStrut(3));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(3));
        textos.add(detalle);

        JPanel estado = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        estado.setOpaque(false);
        estado.add(switch (alerta.severidad()) {
            case ALTA -> Etiqueta.peligro("Alta");
            case MEDIA -> Etiqueta.alerta("Media");
            case BAJA -> Etiqueta.suave("Baja");
        });
        tarjeta.add(textos, BorderLayout.CENTER);
        tarjeta.add(estado, BorderLayout.EAST);
        return tarjeta;
    }
}
