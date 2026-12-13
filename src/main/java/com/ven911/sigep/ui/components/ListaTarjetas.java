package com.ven911.sigep.ui.components;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.function.Function;

/** Lista vertical de tarjetas con estado vacio. */
public final class ListaTarjetas<T> extends JPanel {

    private final Function<T, JComponent> fabrica;
    private final JPanel contenedor = new JPanel();

    public ListaTarjetas(Function<T, JComponent> fabrica) {
        super(new BorderLayout());
        this.fabrica = fabrica;
        setOpaque(false);
        contenedor.setOpaque(false);
        contenedor.setLayout(new javax.swing.BoxLayout(contenedor, javax.swing.BoxLayout.Y_AXIS));
        JScrollPane scroll = Scroll.vertical(contenedor);
        add(scroll, BorderLayout.CENTER);
    }

    public void mostrar(List<T> items) {
        contenedor.removeAll();
        if (items.isEmpty()) {
            contenedor.add(mensaje("No hay registros para mostrar"));
        } else {
            for (T item : items) {
                JComponent tarjeta = fabrica.apply(item);
                tarjeta.setAlignmentX(LEFT_ALIGNMENT);
                tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, tarjeta.getPreferredSize().height));
                contenedor.add(tarjeta);
                contenedor.add(javax.swing.Box.createVerticalStrut(12));
            }
        }
        contenedor.revalidate();
        contenedor.repaint();
    }

    public static JComponent mensaje(String texto) {
        Tarjeta tarjeta = new Tarjeta();
        javax.swing.JLabel etiqueta = new javax.swing.JLabel(texto);
        etiqueta.setFont(com.ven911.sigep.ui.theme.Tema.fuente(java.awt.Font.PLAIN, 12));
        etiqueta.setForeground(com.ven911.sigep.ui.theme.Tema.SUAVE);
        tarjeta.add(etiqueta, BorderLayout.CENTER);
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        return tarjeta;
    }
}
