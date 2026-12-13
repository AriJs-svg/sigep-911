package com.ven911.sigep.ui.dialogs;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Dialogo;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Formulario;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.KeyEvent;

/** Cambio de contrasena, obligatorio en el primer ingreso. */
public final class DialogoPassword {

    private DialogoPassword() {
    }

    public static boolean cambiar(Component padre, ContextoApp contexto, boolean obligatorio) {
        JPasswordField actual = Campos.password(18);
        JPasswordField nueva = Campos.password(18);
        JPasswordField confirmacion = Campos.password(18);

        Formulario formulario = new Formulario();
        formulario.seccion("Credenciales");
        formulario.campo("Contrasena actual", actual);
        formulario.campo("Nueva contrasena", nueva);
        formulario.campo("Confirmar nueva contrasena", confirmacion);
        formulario.nota("La nueva contrasena debe tener al menos 10 caracteres, con mayusculas, minusculas,"
                + " numeros y un simbolo. No se permite reutilizar la contrasena actual.");

        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 12));
        JLabel titulo = new JLabel(obligatorio ? "Debe actualizar su contrasena" : "Actualizar contrasena");
        titulo.setFont(Tema.fuente(Font.BOLD, 14));
        titulo.setForeground(Tema.TEXTO);
        tarjeta.add(titulo, BorderLayout.NORTH);
        tarjeta.add(formulario, BorderLayout.CENTER);

        JDialog dialogo = Dialogo.base(SwingUtilities.getWindowAncestor(padre),
                obligatorio ? "Primer ingreso" : "Cambio de contrasena",
                obligatorio ? "Por seguridad, defina una contrasena personal antes de continuar."
                        : "Ingrese su contrasena actual y la nueva.",
                tarjeta);
        JPanel pie = Dialogo.pie();
        boolean[] resultado = {false};
        if (!obligatorio) {
            pie.add(Botones.secundario("Cancelar", dialogo::dispose));
            pie.add(javax.swing.Box.createHorizontalStrut(8));
        }
        pie.add(Botones.primario("Actualizar contrasena", () -> {
            try {
                contexto.autenticacion().cambiarPassword(Campos.texto(actual), Campos.texto(nueva),
                        Campos.texto(confirmacion));
                resultado[0] = true;
                dialogo.dispose();
                if (!obligatorio) {
                    Errores.exito(padre, "Su contrasena fue actualizada correctamente.");
                }
            } catch (RuntimeException e) {
                Errores.mostrar(dialogo, e);
            }
        }));
        dialogo.add(pie, BorderLayout.SOUTH);
        if (obligatorio) {
            dialogo.getRootPane().registerKeyboardAction(e -> {
            }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
            dialogo.setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        }
        Dialogo.mostrar(dialogo);
        return resultado[0];
    }

    public static void abrir(Component padre, ContextoApp contexto) {
        cambiar(padre, contexto, false);
    }
}
