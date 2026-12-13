package com.ven911.sigep.ui;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.ui.theme.Tema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Punto de entrada de SIGEP-911. */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        System.setProperty("sun.java2d.uiScale.enabled", "true");
        Tema.instalar();
        ContextoApp contexto;
        try {
            contexto = ContextoApp.crear();
            contexto.iniciar();
        } catch (RuntimeException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "<html><div style='width:420px'>No se pudo iniciar SIGEP-911.<br><br>"
                            + e.getMessage() + "</div></html>",
                    "Error de inicio", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new LoginFrame(contexto).setVisible(true));
    }
}
