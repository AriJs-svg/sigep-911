package com.ven911.sigep.ui.components;

import com.ven911.sigep.ui.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.function.Supplier;

/** Dialogos modales con encabezado institucional y pie de acciones. */
public final class Dialogo {

    private Dialogo() {
    }

    public static void formulario(Component padre, String titulo, String subtitulo, JComponent contenido,
                                  Supplier<Boolean> guardar) {
        Window duenio = ventana(padre);
        JDialog dialogo = base(duenio, titulo, subtitulo, contenido);
        JPanel pie = pie();
        pie.add(Botones.secundario("Cancelar", dialogo::dispose));
        pie.add(javax.swing.Box.createHorizontalStrut(8));
        pie.add(Botones.primario("Guardar", () -> {
            try {
                if (Boolean.TRUE.equals(guardar.get())) {
                    dialogo.dispose();
                }
            } catch (RuntimeException e) {
                Errores.mostrar(dialogo, e);
            }
        }));
        dialogo.add(pie, BorderLayout.SOUTH);
        mostrar(dialogo);
    }

    public static void detalle(Component padre, String titulo, String subtitulo, JComponent contenido) {
        JDialog dialogo = base(ventana(padre), titulo, subtitulo, contenido);
        JPanel pie = pie();
        pie.add(Botones.secundario("Cerrar", dialogo::dispose));
        dialogo.add(pie, BorderLayout.SOUTH);
        mostrar(dialogo);
    }

    public static JDialog base(Window duenio, String titulo, String subtitulo, JComponent contenido) {
        JDialog dialogo = new JDialog(duenio, titulo, JDialog.ModalityType.APPLICATION_MODAL);
        dialogo.setLayout(new BorderLayout());
        dialogo.getContentPane().setBackground(Tema.FONDO);

        JPanel encabezado = new JPanel(new BorderLayout(0, 3));
        encabezado.setBackground(Tema.AZUL_OSCURO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(Tema.fuente(Font.BOLD, 17));
        tituloLabel.setForeground(Color.WHITE);
        encabezado.add(tituloLabel, BorderLayout.NORTH);
        if (subtitulo != null && !subtitulo.isBlank()) {
            JLabel subLabel = new JLabel(subtitulo);
            subLabel.setFont(Tema.fuente(Font.PLAIN, 11));
            subLabel.setForeground(new Color(203, 213, 225));
            encabezado.add(subLabel, BorderLayout.SOUTH);
        }
        dialogo.add(encabezado, BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        cuerpo.add(Scroll.vertical(contenido), BorderLayout.CENTER);
        dialogo.add(cuerpo, BorderLayout.CENTER);

        dialogo.getRootPane().registerKeyboardAction(e -> dialogo.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        return dialogo;
    }

    public static JPanel pie() {
        JPanel pie = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 10));
        pie.setBackground(Tema.SUPERFICIE);
        pie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(6, 18, 6, 18)));
        return pie;
    }

    public static void mostrar(JDialog dialogo) {
        dialogo.pack();
        Dimension tamano = dialogo.getSize();
        int ancho = Math.min(940, Math.max(560, tamano.width + 20));
        int alto = Math.min(780, Math.max(360, tamano.height + 10));
        dialogo.setSize(ancho, alto);
        dialogo.setLocationRelativeTo(dialogo.getOwner());
        dialogo.setVisible(true);
    }

    private static Window ventana(Component componente) {
        return componente == null ? null : SwingUtilities.getWindowAncestor(componente);
    }
}
