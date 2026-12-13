package com.ven911.sigep.ui.components;

import com.ven911.sigep.ui.theme.Tema;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

/** Visor de fotografia con recorte centrado y marcador cuando no hay imagen. */
public final class VisorFoto extends JComponent {

    private BufferedImage imagen;
    private String marcador = "Sin fotografia";

    public VisorFoto() {
        setPreferredSize(new Dimension(260, 200));
        setMinimumSize(new Dimension(120, 100));
    }

    public void cargar(Path ruta) {
        imagen = null;
        if (ruta != null && Files.isRegularFile(ruta)) {
            try {
                imagen = ImageIO.read(ruta.toFile());
            } catch (Exception e) {
                imagen = null;
            }
        }
        repaint();
    }

    public void marcador(String texto) {
        this.marcador = texto;
        this.imagen = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = getWidth();
        int alto = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Double(0, 0, ancho - 1, alto - 1, 14, 14);
        g2.setColor(Tema.GRIS_FONDO);
        g2.fill(forma);
        if (imagen != null) {
            g2.clip(forma);
            double escala = Math.max((double) ancho / imagen.getWidth(), (double) alto / imagen.getHeight());
            int w = (int) Math.ceil(imagen.getWidth() * escala);
            int h = (int) Math.ceil(imagen.getHeight() * escala);
            int x = (ancho - w) / 2;
            int y = (alto - h) / 2;
            g2.drawImage(imagen, x, y, w, h, null);
        } else {
            g2.setColor(Tema.BORDE);
            g2.setStroke(new BasicStroke(1.4f));
            g2.draw(forma);
            int cx = ancho / 2;
            int cy = alto / 2 - 8;
            g2.setColor(new Color(148, 163, 184));
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(new RoundRectangle2D.Double(cx - 26, cy - 18, 52, 38, 6, 6));
            g2.draw(new java.awt.geom.Ellipse2D.Double(cx - 18, cy - 10, 8, 8));
            g2.draw(new java.awt.geom.Path2D.Double() {
                {
                    moveTo(cx - 22, cy + 16);
                    lineTo(cx - 6, cy);
                    lineTo(cx + 4, cy + 9);
                    lineTo(cx + 12, cy + 2);
                    lineTo(cx + 24, cy + 16);
                }
            });
            g2.setFont(Tema.fuente(Font.PLAIN, 11));
            int textoAncho = g2.getFontMetrics().stringWidth(marcador);
            g2.drawString(marcador, cx - textoAncho / 2, alto - 16);
        }
        g2.dispose();
    }
}
