package com.ven911.sigep.ui.theme;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

/** Paleta, tipografia y ajustes globales de FlatLaf. */
public final class Tema {

    public static final Color AZUL = new Color(15, 76, 117);
    public static final Color AZUL_OSCURO = new Color(9, 52, 82);
    public static final Color AZUL_MEDIO = new Color(21, 101, 132);
    public static final Color ACENTO = new Color(42, 157, 143);
    public static final Color FONDO = new Color(242, 245, 249);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color TEXTO = new Color(30, 41, 59);
    public static final Color SUAVE = new Color(100, 116, 139);
    public static final Color BORDE = new Color(226, 232, 240);
    public static final Color VERDE = new Color(31, 111, 64);
    public static final Color VERDE_FONDO = new Color(232, 245, 233);
    public static final Color AMBAR = new Color(161, 98, 7);
    public static final Color AMBAR_FONDO = new Color(255, 244, 224);
    public static final Color ROJO = new Color(179, 38, 30);
    public static final Color ROJO_FONDO = new Color(253, 236, 234);
    public static final Color MORADO = new Color(106, 76, 147);
    public static final Color MORADO_FONDO = new Color(241, 236, 248);
    public static final Color CIAN = new Color(14, 116, 144);
    public static final Color CIAN_FONDO = new Color(224, 242, 254);
    public static final Color GRIS_FONDO = new Color(241, 245, 249);

    private static final String FAMILIA = "Segoe UI";

    private Tema() {
    }

    public static void instalar() {
        System.setProperty("flatlaf.useWindowDecorations", "true");
        FlatLightLaf.setup();
        UIManager.put("defaultFont", fuente(Font.PLAIN, 13));
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", new Color(42, 157, 143, 90));
        UIManager.put("Component.borderColor", BORDE);
        UIManager.put("Component.disabledBorderColor", new Color(226, 232, 240, 140));
        UIManager.put("Panel.background", FONDO);
        UIManager.put("ScrollPane.background", FONDO);
        UIManager.put("Viewport.background", FONDO);
        UIManager.put("Table.background", SUPERFICIE);
        UIManager.put("Table.alternateRowColor", new Color(248, 250, 252));
        UIManager.put("TableHeader.background", new Color(241, 245, 249));
        UIManager.put("TableHeader.foreground", SUAVE);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDE);
        UIManager.put("Table.rowHeight", 34);
        UIManager.put("TabbedPane.showTabSeparators", false);
        UIManager.put("TabbedPane.selectedBackground", SUPERFICIE);
        UIManager.put("TabbedPane.underlineColor", ACENTO);
        UIManager.put("TabbedPane.focusColor", new Color(0, 0, 0, 0));
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("ToolTip.background", AZUL_OSCURO);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
    }

    public static Font fuente(int estilo, int tamano) {
        return new Font(FAMILIA, estilo, tamano);
    }

    public static Font titulo(int tamano) {
        return fuente(Font.BOLD, tamano);
    }
}
