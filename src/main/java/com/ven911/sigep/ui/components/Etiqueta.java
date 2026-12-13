package com.ven911.sigep.ui.components;

import com.ven911.sigep.ui.theme.Tema;

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Etiqueta tipo pildora para estados y categorias. */
public final class Etiqueta extends JLabel {

    private final Color fondo;
    private final Color colorTexto;

    private Etiqueta(String etiqueta, Color fondo, Color texto) {
        super(etiqueta, SwingConstants.CENTER);
        this.fondo = fondo;
        this.colorTexto = texto;
        setFont(Tema.fuente(java.awt.Font.BOLD, 11));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10));
    }

    public static Etiqueta de(String etiqueta, Color fondo, Color texto) {
        return new Etiqueta(etiqueta, fondo, texto);
    }

    public static Etiqueta suave(String etiqueta) {
        return new Etiqueta(etiqueta, Tema.GRIS_FONDO, Tema.SUAVE);
    }

    public static Etiqueta acento(String etiqueta) {
        return new Etiqueta(etiqueta, Tema.CIAN_FONDO, Tema.CIAN);
    }

    public static Etiqueta exito(String etiqueta) {
        return new Etiqueta(etiqueta, Tema.VERDE_FONDO, Tema.VERDE);
    }

    public static Etiqueta alerta(String etiqueta) {
        return new Etiqueta(etiqueta, Tema.AMBAR_FONDO, Tema.AMBAR);
    }

    public static Etiqueta peligro(String etiqueta) {
        return new Etiqueta(etiqueta, Tema.ROJO_FONDO, Tema.ROJO);
    }

    public static Etiqueta info(String etiqueta) {
        return new Etiqueta(etiqueta, Tema.MORADO_FONDO, Tema.MORADO);
    }

    public static Etiqueta estado(com.ven911.sigep.domain.EstadoBien estado) {
        return switch (estado) {
            case ACTIVO -> exito(estado.etiqueta());
            case ASIGNADO -> acento(estado.etiqueta());
            case EN_MANTENIMIENTO -> alerta(estado.etiqueta());
            case PENDIENTE_INSPECCION -> info(estado.etiqueta());
            case EN_PRESTAMO -> info(estado.etiqueta());
            case DESINCORPORADO, EXTRAVIADO -> peligro(estado.etiqueta());
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Color getForeground() {
        return colorTexto;
    }
}
