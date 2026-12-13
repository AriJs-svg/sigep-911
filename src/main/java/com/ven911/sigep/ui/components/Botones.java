package com.ven911.sigep.ui.components;

import com.ven911.sigep.ui.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Fabrica de botones con jerarquia visual. */
public final class Botones {

    private Botones() {
    }

    public static JButton primario(String texto, Runnable accion) {
        return crear(texto, null, Tema.AZUL, Color.WHITE, null, accion);
    }

    public static JButton primario(String texto, Icono.Tipo icono, Runnable accion) {
        return crear(texto, icono, Tema.AZUL, Color.WHITE, null, accion);
    }

    public static JButton secundario(String texto, Runnable accion) {
        return crear(texto, null, Color.WHITE, Tema.AZUL, Tema.BORDE, accion);
    }

    public static JButton secundario(String texto, Icono.Tipo icono, Runnable accion) {
        return crear(texto, icono, Color.WHITE, Tema.AZUL, Tema.BORDE, accion);
    }

    public static JButton peligro(String texto, Runnable accion) {
        return crear(texto, null, Tema.ROJO, Color.WHITE, null, accion);
    }

    public static JButton peligro(String texto, Icono.Tipo icono, Runnable accion) {
        return crear(texto, icono, Tema.ROJO, Color.WHITE, null, accion);
    }

    public static JButton fantasma(String texto, Icono.Tipo icono, Runnable accion) {
        JButton boton = crear(texto, icono, new Color(0, 0, 0, 0), Tema.SUAVE, null, accion);
        boton.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return boton;
    }

    public static JButton crear(String texto, Icono.Tipo icono, Color fondo, Color textoColor, Color borde,
                                Runnable accion) {
        JButton boton = new JButton(texto);
        if (icono != null) {
            boton.setIcon(new Icono(icono, 16, textoColor));
            boton.setIconTextGap(7);
        }
        boton.setFont(Tema.fuente(java.awt.Font.BOLD, 12));
        boton.setForeground(textoColor);
        boton.setBackground(fondo);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setFocusPainted(false);
        boton.setOpaque(fondo.getAlpha() > 0);
        boton.setBorder(BorderFactory.createCompoundBorder(
                borde == null ? null : BorderFactory.createLineBorder(borde),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        boton.putClientProperty("JButton.buttonType", "roundRect");
        if (fondo.getAlpha() > 0) {
            Color normal = fondo;
            Color hover = fondo.darker();
            boton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    boton.setBackground(hover);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    boton.setBackground(normal);
                }
            });
        }
        if (accion != null) {
            boton.addActionListener(e -> accion.run());
        }
        return boton;
    }

    public static JButton pequeno(String texto, Icono.Tipo icono, Runnable accion) {
        JButton boton = crear(texto, icono, Color.WHITE, Tema.AZUL, Tema.BORDE, accion);
        boton.setFont(Tema.fuente(java.awt.Font.PLAIN, 11));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE), BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return boton;
    }
}
