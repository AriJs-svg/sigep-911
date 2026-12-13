package com.ven911.sigep.ui.components;

import com.ven911.sigep.ui.theme.Tema;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Circulo con iniciales para personas y usuarios. */
public final class Avatar extends JComponent {

    private final String iniciales;
    private final int tamano;
    private final Color fondo;

    public Avatar(String iniciales, int tamano, Color fondo) {
        this.iniciales = iniciales;
        this.tamano = tamano;
        this.fondo = fondo;
        setPreferredSize(new Dimension(tamano, tamano));
        setMinimumSize(new Dimension(tamano, tamano));
        setMaximumSize(new Dimension(tamano, tamano));
    }

    public Avatar(String iniciales, int tamano) {
        this(iniciales, tamano, Tema.ACENTO);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondo);
        g2.fillOval(0, 0, tamano, tamano);
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.fuente(Font.BOLD, Math.max(10, tamano / 3)));
        FontMetrics fm = g2.getFontMetrics();
        int x = (tamano - fm.stringWidth(iniciales)) / 2;
        int y = (tamano - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(iniciales, x, y);
        g2.dispose();
    }
}
