package com.ven911.sigep.ui.components;

import com.ven911.sigep.ui.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/** Tarjeta con titulo, subtitulo y cuerpo. */
public final class Seccion extends Tarjeta {

    private final JPanel contenido = new JPanel();

    public Seccion(String titulo) {
        this(titulo, null);
    }

    public Seccion(String titulo, String subtitulo) {
        super(new BorderLayout(0, 12));
        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.X_AXIS));
        JPanel barra = new JPanel();
        barra.setBackground(Tema.ACENTO);
        barra.setPreferredSize(new java.awt.Dimension(4, 30));
        barra.setMaximumSize(new java.awt.Dimension(4, 30));
        encabezado.add(barra);
        encabezado.add(javax.swing.Box.createHorizontalStrut(10));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(Tema.fuente(Font.BOLD, 14));
        etiqueta.setForeground(Tema.TEXTO);
        textos.add(etiqueta);
        if (subtitulo != null) {
            JLabel sub = new JLabel(subtitulo);
            sub.setFont(Tema.fuente(Font.PLAIN, 11));
            sub.setForeground(Tema.SUAVE);
            textos.add(sub);
        }
        encabezado.add(textos);
        add(encabezado, BorderLayout.NORTH);

        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        add(contenido, BorderLayout.CENTER);
    }

    public JPanel contenido() {
        return contenido;
    }

    public Seccion agregar(JComponent componente) {
        componente.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(componente);
        return this;
    }

    public Seccion separacion(int alto) {
        contenido.add(javax.swing.Box.createVerticalStrut(alto));
        return this;
    }

    public static Seccion simple(String titulo, JComponent... componentes) {
        Seccion seccion = new Seccion(titulo);
        for (JComponent componente : componentes) {
            seccion.agregar(componente);
        }
        return seccion;
    }

    public static JLabel clave(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.fuente(Font.PLAIN, 11));
        etiqueta.setForeground(Tema.SUAVE);
        return etiqueta;
    }

    public static JLabel valor(String texto) {
        JLabel etiqueta = new JLabel(texto == null || texto.isBlank() ? "—" : texto);
        etiqueta.setFont(Tema.fuente(Font.PLAIN, 13));
        etiqueta.setForeground(Tema.TEXTO);
        etiqueta.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        return etiqueta;
    }

    public static JPanel dato(String clave, String valor) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(clave(clave));
        panel.add(valor(valor));
        return panel;
    }

    public static JPanel dato(String clave, String valor, Color colorValor) {
        JPanel panel = dato(clave, valor);
        ((JLabel) panel.getComponent(1)).setForeground(colorValor);
        return panel;
    }
}
