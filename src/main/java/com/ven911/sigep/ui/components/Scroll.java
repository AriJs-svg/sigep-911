package com.ven911.sigep.ui.components;

import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import java.awt.Dimension;

/** Utilidades de desplazamiento. */
public final class Scroll {

    private Scroll() {
    }

    public static JScrollPane vertical(JComponent vista) {
        JScrollPane scroll = new JScrollPane(vista);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    public static JScrollPane conBorde(JComponent vista) {
        JScrollPane scroll = vertical(vista);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(com.ven911.sigep.ui.theme.Tema.BORDE));
        scroll.getViewport().setBackground(com.ven911.sigep.ui.theme.Tema.SUPERFICIE);
        return scroll;
    }

    public static JComponent envolver(JComponent vista, int margen) {
        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(margen, margen, margen, margen));
        panel.add(vista, java.awt.BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(800, 600));
        return panel;
    }
}
