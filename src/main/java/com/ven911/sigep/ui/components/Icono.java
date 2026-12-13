package com.ven911.sigep.ui.components;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Iconografia vectorial sencilla y consistente. */
public final class Icono implements Icon {

    public enum Tipo {
        BUSCAR, MAS, ATRAS, ACTUALIZAR, SALIR, EDITAR, ELIMINAR, DOCUMENTO, FOTO, ALERTA, CHECK, CAJA,
        PERSONA, LLAVE, HERRAMIENTA, ESCUDO, GRAFICO, RELOJ, CANDADO, UBICACION, DINERO, FLECHA, LISTA,
        OJO, OJO_CERRADO, CASA
    }

    private final Tipo tipo;
    private final int tamano;
    private final Color color;

    public Icono(Tipo tipo, int tamano, Color color) {
        this.tipo = tipo;
        this.tamano = tamano;
        this.color = color;
    }

    public static Icono de(Tipo tipo, Color color) {
        return new Icono(tipo, 18, color);
    }

    public static Icono de(Tipo tipo) {
        return new Icono(tipo, 18, new Color(71, 85, 105));
    }

    @Override
    public int getIconWidth() {
        return tamano;
    }

    @Override
    public int getIconHeight() {
        return tamano;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double escala = tamano / 20.0;
        g2.translate(x, y);
        g2.scale(escala, escala);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dibujar(g2);
        g2.dispose();
    }

    private void dibujar(Graphics2D g2) {
        switch (tipo) {
            case BUSCAR -> {
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 9, 9));
                g2.draw(new Line2D.Double(11.5, 11.5, 16.5, 16.5));
            }
            case MAS -> {
                g2.draw(new Line2D.Double(10, 4, 10, 16));
                g2.draw(new Line2D.Double(4, 10, 16, 10));
            }
            case ATRAS -> {
                g2.draw(new Line2D.Double(16, 10, 4.5, 10));
                g2.draw(new Line2D.Double(9, 4.5, 4.5, 10));
                g2.draw(new Line2D.Double(9, 15.5, 4.5, 10));
            }
            case FLECHA -> {
                g2.draw(new Line2D.Double(4, 10, 16, 10));
                g2.draw(new Line2D.Double(11, 5, 16, 10));
                g2.draw(new Line2D.Double(11, 15, 16, 10));
            }
            case ACTUALIZAR -> {
                g2.draw(new Arc2D.Double(3.5, 3.5, 13, 13, 40, 280, Arc2D.OPEN));
                Path2D punta = new Path2D.Double();
                punta.moveTo(15.5, 3);
                punta.lineTo(16.8, 7.2);
                punta.lineTo(12.6, 6.4);
                punta.closePath();
                g2.fill(punta);
            }
            case SALIR -> {
                g2.draw(new RoundRectangle2D.Double(3.5, 3.5, 8, 13, 2, 2));
                g2.draw(new Line2D.Double(9, 10, 17, 10));
                g2.draw(new Line2D.Double(14, 7, 17, 10));
                g2.draw(new Line2D.Double(14, 13, 17, 10));
            }
            case EDITAR -> {
                g2.draw(new Line2D.Double(4, 16, 5, 12.5));
                g2.draw(new Line2D.Double(5, 12.5, 13.5, 4));
                g2.draw(new Line2D.Double(13.5, 4, 16, 6.5));
                g2.draw(new Line2D.Double(16, 6.5, 7.5, 15));
                g2.draw(new Line2D.Double(7.5, 15, 4, 16));
            }
            case ELIMINAR -> {
                g2.draw(new Line2D.Double(4, 6, 16, 6));
                g2.draw(new Line2D.Double(8, 6, 8.5, 3.5));
                g2.draw(new Line2D.Double(12, 6, 11.5, 3.5));
                g2.draw(new Line2D.Double(8.5, 3.5, 11.5, 3.5));
                g2.draw(new RoundRectangle2D.Double(5.5, 6, 9, 10.5, 2, 2));
                g2.draw(new Line2D.Double(8.5, 9, 8.5, 13.5));
                g2.draw(new Line2D.Double(11.5, 9, 11.5, 13.5));
            }
            case DOCUMENTO -> {
                Path2D hoja = new Path2D.Double();
                hoja.moveTo(5, 2.5);
                hoja.lineTo(12, 2.5);
                hoja.lineTo(15.5, 6);
                hoja.lineTo(15.5, 17.5);
                hoja.lineTo(5, 17.5);
                hoja.closePath();
                g2.draw(hoja);
                g2.draw(new Line2D.Double(12, 2.5, 12, 6));
                g2.draw(new Line2D.Double(12, 6, 15.5, 6));
                g2.draw(new Line2D.Double(7.5, 9.5, 13, 9.5));
                g2.draw(new Line2D.Double(7.5, 12.5, 13, 12.5));
            }
            case FOTO -> {
                g2.draw(new RoundRectangle2D.Double(3, 4.5, 14, 11, 2, 2));
                g2.draw(new Ellipse2D.Double(6, 7, 2.5, 2.5));
                Path2D montana = new Path2D.Double();
                montana.moveTo(4.5, 14);
                montana.lineTo(8.5, 10);
                montana.lineTo(11, 12.5);
                montana.lineTo(13, 10.5);
                montana.lineTo(15.5, 14);
                g2.draw(montana);
            }
            case ALERTA -> {
                Path2D triangulo = new Path2D.Double();
                triangulo.moveTo(10, 2.5);
                triangulo.lineTo(18, 17);
                triangulo.lineTo(2, 17);
                triangulo.closePath();
                g2.draw(triangulo);
                g2.draw(new Line2D.Double(10, 7.5, 10, 12));
                g2.fill(new Ellipse2D.Double(9.1, 13.8, 1.8, 1.8));
            }
            case CHECK -> {
                g2.draw(new Line2D.Double(3.5, 10.5, 8, 15));
                g2.draw(new Line2D.Double(8, 15, 16.5, 5));
            }
            case CAJA -> {
                g2.draw(new RoundRectangle2D.Double(3, 6, 14, 11, 1.5, 1.5));
                g2.draw(new Line2D.Double(3, 9.5, 17, 9.5));
                g2.draw(new Line2D.Double(10, 9.5, 10, 17));
                g2.draw(new Line2D.Double(3, 6, 6, 3));
                g2.draw(new Line2D.Double(17, 6, 14, 3));
                g2.draw(new Line2D.Double(6, 3, 14, 3));
            }
            case PERSONA -> {
                g2.draw(new Ellipse2D.Double(6.5, 3, 7, 7));
                g2.draw(new Arc2D.Double(3.5, 11, 13, 12, 0, 180, Arc2D.OPEN));
            }
            case LLAVE -> {
                g2.draw(new Ellipse2D.Double(3, 3, 7, 7));
                g2.draw(new Line2D.Double(9, 9, 17, 17));
                g2.draw(new Line2D.Double(14, 14, 16.5, 11.5));
                g2.draw(new Line2D.Double(16.5, 16.5, 18, 15));
            }
            case HERRAMIENTA -> {
                g2.draw(new Line2D.Double(4, 16, 13, 7));
                g2.draw(new Arc2D.Double(10, 3, 8, 8, 40, 230, Arc2D.OPEN));
                g2.draw(new Line2D.Double(4, 16, 3, 17));
            }
            case ESCUDO -> {
                Path2D escudo = new Path2D.Double();
                escudo.moveTo(10, 2.5);
                escudo.lineTo(16.5, 5);
                escudo.lineTo(16.5, 10.5);
                escudo.curveTo(16.5, 14.5, 13.5, 16.8, 10, 18);
                escudo.curveTo(6.5, 16.8, 3.5, 14.5, 3.5, 10.5);
                escudo.lineTo(3.5, 5);
                escudo.closePath();
                g2.draw(escudo);
                g2.draw(new Line2D.Double(7, 10, 9.2, 12.2));
                g2.draw(new Line2D.Double(9.2, 12.2, 13, 8));
            }
            case GRAFICO -> {
                g2.draw(new Line2D.Double(3, 17, 17, 17));
                g2.fill(new RoundRectangle2D.Double(5, 11, 2.6, 5, 1, 1));
                g2.fill(new RoundRectangle2D.Double(9.2, 7, 2.6, 9, 1, 1));
                g2.fill(new RoundRectangle2D.Double(13.4, 9, 2.6, 7, 1, 1));
            }
            case RELOJ -> {
                g2.draw(new Ellipse2D.Double(3, 3, 14, 14));
                g2.draw(new Line2D.Double(10, 6, 10, 10.5));
                g2.draw(new Line2D.Double(10, 10.5, 13, 12));
            }
            case CANDADO -> {
                g2.draw(new RoundRectangle2D.Double(4.5, 9, 11, 8.5, 2, 2));
                g2.draw(new Arc2D.Double(6.5, 3, 7, 10, 0, 180, Arc2D.OPEN));
                g2.fill(new Ellipse2D.Double(9.2, 12, 1.6, 1.6));
            }
            case UBICACION -> {
                Path2D pin = new Path2D.Double();
                pin.moveTo(10, 18);
                pin.curveTo(5, 12, 4, 9, 4, 7.5);
                pin.curveTo(4, 4, 6.7, 2, 10, 2);
                pin.curveTo(13.3, 2, 16, 4, 16, 7.5);
                pin.curveTo(16, 9, 15, 12, 10, 18);
                pin.closePath();
                g2.draw(pin);
                g2.draw(new Ellipse2D.Double(8, 5.5, 4, 4));
            }
            case DINERO -> {
                g2.draw(new Ellipse2D.Double(3, 3, 14, 14));
                g2.draw(new Line2D.Double(10, 6, 10, 14));
                g2.draw(new Arc2D.Double(7, 7, 6, 4, 90, -180, Arc2D.OPEN));
                g2.draw(new Arc2D.Double(7, 10, 6, 4, 90, 180, Arc2D.OPEN));
            }
            case LISTA -> {
                for (int i = 0; i < 3; i++) {
                    double y = 5 + i * 5;
                    g2.fill(new Ellipse2D.Double(3, y - 1, 2, 2));
                    g2.draw(new Line2D.Double(7, y, 17, y));
                }
            }
            case OJO -> {
                Path2D ojo = new Path2D.Double();
                ojo.moveTo(2.5, 10);
                ojo.curveTo(5, 5.5, 15, 5.5, 17.5, 10);
                ojo.curveTo(15, 14.5, 5, 14.5, 2.5, 10);
                ojo.closePath();
                g2.draw(ojo);
                g2.fill(new Ellipse2D.Double(8, 8, 4, 4));
            }
            case OJO_CERRADO -> {
                Path2D ojo = new Path2D.Double();
                ojo.moveTo(2.5, 10);
                ojo.curveTo(5, 5.5, 15, 5.5, 17.5, 10);
                ojo.curveTo(15, 14.5, 5, 14.5, 2.5, 10);
                ojo.closePath();
                g2.draw(ojo);
                g2.fill(new Ellipse2D.Double(8, 8, 4, 4));
                g2.draw(new Line2D.Double(4, 4, 16, 16));
            }
            case CASA -> {
                g2.draw(new Line2D.Double(3, 9.5, 10, 3));
                g2.draw(new Line2D.Double(17, 9.5, 10, 3));
                g2.draw(new Line2D.Double(5, 8.5, 5, 17));
                g2.draw(new Line2D.Double(15, 8.5, 15, 17));
                g2.draw(new Line2D.Double(5, 17, 15, 17));
                g2.draw(new RoundRectangle2D.Double(8, 11.5, 4, 5.5, 1, 1));
            }
        }
    }
}
