package com.ven911.sigep.ui.components;

import com.ven911.sigep.ui.theme.Tema;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Historial vertical con nodos de color. */
public final class LineaTiempo extends JPanel {

    public LineaTiempo() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void vaciar() {
        removeAll();
        revalidate();
        repaint();
    }

    public void agregar(String fecha, String titulo, String detalle, Color color) {
        JPanel fila = new JPanel(new BorderLayout(10, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        JLabel fechaLabel = new JLabel(fecha);
        fechaLabel.setFont(Tema.fuente(Font.PLAIN, 10));
        fechaLabel.setForeground(Tema.SUAVE);
        fechaLabel.setHorizontalAlignment(JLabel.RIGHT);
        fechaLabel.setPreferredSize(new Dimension(92, 40));

        Nodo nodo = new Nodo(color);
        JPanel izquierda = new JPanel(new BorderLayout(6, 0));
        izquierda.setOpaque(false);
        izquierda.setPreferredSize(new Dimension(124, 40));
        izquierda.add(fechaLabel, BorderLayout.CENTER);
        izquierda.add(nodo, BorderLayout.EAST);
        fila.add(izquierda, BorderLayout.WEST);

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(Tema.fuente(Font.BOLD, 12));
        tituloLabel.setForeground(Tema.TEXTO);
        contenido.add(tituloLabel);
        if (detalle != null && !detalle.isBlank()) {
            JLabel detalleLabel = new JLabel("<html><div style='width:520px'>" + detalle + "</div></html>");
            detalleLabel.setFont(Tema.fuente(Font.PLAIN, 11));
            detalleLabel.setForeground(Tema.SUAVE);
            contenido.add(detalleLabel);
        }
        contenido.add(Box.createVerticalStrut(10));
        fila.add(contenido, BorderLayout.CENTER);
        fila.putClientProperty("fila", Boolean.TRUE);
        add(fila);
    }

    private static final class Nodo extends JComponent {
        private final Color color;

        private Nodo(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(26, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(203, 213, 225));
            g2.fillRect(getWidth() / 2 - 1, 0, 2, getHeight());
            g2.setColor(color);
            g2.fillOval(getWidth() / 2 - 5, 6, 10, 10);
            g2.setColor(Color.WHITE);
            g2.fillOval(getWidth() / 2 - 2, 9, 4, 4);
            g2.dispose();
        }
    }
}
