package com.ven911.sigep.ui.components;

import com.ven911.sigep.ui.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/** Panel con esquinas redondeadas, fondo y sombra suave. */
public class Tarjeta extends JPanel {

    private Color fondo = Tema.SUPERFICIE;
    private Color borde = new Color(226, 232, 240, 160);
    private int radio = 16;
    private boolean sombra = true;

    public Tarjeta() {
        this(new java.awt.BorderLayout());
    }

    public Tarjeta(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    public Tarjeta fondo(Color color) {
        this.fondo = color;
        repaint();
        return this;
    }

    public Tarjeta borde(Color color) {
        this.borde = color;
        repaint();
        return this;
    }

    public Tarjeta radio(int valor) {
        this.radio = valor;
        repaint();
        return this;
    }

    public Tarjeta sinSombra() {
        this.sombra = false;
        repaint();
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = getWidth() - 1;
        int alto = getHeight() - 1;
        if (sombra) {
            g2.setColor(new Color(15, 23, 42, 14));
            g2.fillRoundRect(2, 3, ancho - 3, alto - 3, radio, radio);
        }
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, ancho - 2, alto - 2, radio, radio);
        if (borde != null) {
            g2.setColor(borde);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, ancho - 2, alto - 2, radio, radio);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
