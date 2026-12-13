package com.ven911.sigep.ui.components;

import com.ven911.sigep.ui.theme.Tema;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Formulario en dos columnas con etiquetas y secciones. */
public final class Formulario extends JPanel {

    private final GridBagLayout layout = new GridBagLayout();
    private int fila;
    private int columna;

    public Formulario() {
        setLayout(layout);
        setOpaque(false);
    }

    public Formulario seccion(String titulo) {
        if (columna > 0) {
            fila++;
            columna = 0;
        }
        JLabel etiqueta = new JLabel(titulo.toUpperCase());
        etiqueta.setFont(Tema.fuente(Font.BOLD, 11));
        etiqueta.setForeground(Tema.AZUL_MEDIO);
        etiqueta.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 6, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila++;
        gbc.gridwidth = 4;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        add(etiqueta, gbc);
        return this;
    }

    public Formulario campo(String etiqueta, JComponent campo) {
        if (columna >= 4) {
            columna = 0;
            fila++;
        }
        GridBagConstraints gbcEtiqueta = new GridBagConstraints();
        gbcEtiqueta.gridx = columna;
        gbcEtiqueta.gridy = fila;
        gbcEtiqueta.anchor = GridBagConstraints.WEST;
        gbcEtiqueta.insets = new Insets(4, columna == 0 ? 0 : 18, 4, 8);
        JLabel label = new JLabel(etiqueta);
        label.setFont(Tema.fuente(Font.PLAIN, 11));
        label.setForeground(Tema.SUAVE);
        add(label, gbcEtiqueta);

        GridBagConstraints gbcCampo = new GridBagConstraints();
        gbcCampo.gridx = columna + 1;
        gbcCampo.gridy = fila;
        gbcCampo.weightx = 1;
        gbcCampo.fill = GridBagConstraints.HORIZONTAL;
        gbcCampo.anchor = GridBagConstraints.WEST;
        gbcCampo.insets = new Insets(4, 0, 4, 0);
        add(campo, gbcCampo);
        columna += 2;
        if (columna >= 4) {
            columna = 0;
            fila++;
        }
        return this;
    }

    public Formulario campoAncho(String etiqueta, JComponent campo) {
        if (columna > 0) {
            columna = 0;
            fila++;
        }
        JLabel label = new JLabel(etiqueta);
        label.setFont(Tema.fuente(Font.PLAIN, 11));
        label.setForeground(Tema.SUAVE);
        GridBagConstraints gbcEtiqueta = new GridBagConstraints();
        gbcEtiqueta.gridx = 0;
        gbcEtiqueta.gridy = fila;
        gbcEtiqueta.gridwidth = 4;
        gbcEtiqueta.anchor = GridBagConstraints.WEST;
        gbcEtiqueta.insets = new Insets(4, 0, 2, 0);
        add(label, gbcEtiqueta);
        fila++;
        GridBagConstraints gbcCampo = new GridBagConstraints();
        gbcCampo.gridx = 0;
        gbcCampo.gridy = fila;
        gbcCampo.gridwidth = 4;
        gbcCampo.weightx = 1;
        gbcCampo.fill = GridBagConstraints.HORIZONTAL;
        gbcCampo.insets = new Insets(0, 0, 6, 0);
        add(campo, gbcCampo);
        fila++;
        return this;
    }

    public Formulario nota(String texto) {
        if (columna > 0) {
            columna = 0;
            fila++;
        }
        JLabel nota = new JLabel("<html><div style='width:520px'>" + texto + "</div></html>");
        nota.setFont(Tema.fuente(Font.PLAIN, 11));
        nota.setForeground(Tema.SUAVE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila++;
        gbc.gridwidth = 4;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 0, 0);
        add(nota, gbc);
        return this;
    }

    public Formulario espacio() {
        if (columna > 0) {
            columna = 0;
            fila++;
        }
        JPanel hueco = new JPanel();
        hueco.setOpaque(false);
        hueco.setPreferredSize(new Dimension(1, 6));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila++;
        gbc.gridwidth = 4;
        add(hueco, gbc);
        return this;
    }
}
