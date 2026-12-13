package com.ven911.sigep.ui.components;

import com.ven911.sigep.exception.AutenticacionException;
import com.ven911.sigep.exception.PermisoDenegadoException;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.ui.theme.Tema;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.io.PrintWriter;
import java.io.StringWriter;

/** Presentacion uniforme de errores y confirmaciones. */
public final class Errores {

    private Errores() {
    }

    public static void mostrar(Component padre, Throwable error) {
        if (error instanceof ValidacionException) {
            JOptionPane.showMessageDialog(padre, envolver(error.getMessage()), "Revise los datos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (error instanceof AutenticacionException) {
            JOptionPane.showMessageDialog(padre, envolver(error.getMessage()), "No se pudo iniciar sesion",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (error instanceof PermisoDenegadoException) {
            JOptionPane.showMessageDialog(padre, envolver("Su rol no tiene permiso para realizar esta operacion."),
                    "Acceso restringido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StringWriter traza = new StringWriter();
        error.printStackTrace(new PrintWriter(traza));
        System.err.println(traza);
        JOptionPane.showMessageDialog(padre,
                envolver("Ocurrio un error inesperado: " + error.getMessage()
                        + "\n\nSi el problema persiste, consulte el registro de la aplicacion."),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void exito(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, envolver(mensaje), "Operacion completada",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje, String titulo) {
        return JOptionPane.showConfirmDialog(padre, envolver(mensaje), titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static String envolver(String texto) {
        String limpio = texto == null ? "" : texto;
        return "<html><div style='width:360px'>" + limpio.replace("\n", "<br>") + "</div></html>";
    }

    public static void advertencia(Component padre, String mensaje, String titulo) {
        JOptionPane.showMessageDialog(padre, envolver(mensaje), titulo, JOptionPane.WARNING_MESSAGE);
    }

    public static java.awt.Color colorEstado(String estado) {
        return switch (estado) {
            case "ACTIVO", "VIGENTE", "APROBADA", "CONFORME", "FINALIZADO", "DEVUELTA", "DEVUELTO" ->
                    Tema.VERDE;
            case "ASIGNADO", "EN_PROCESO", "EN_REVISION", "CON_OBSERVACIONES" -> Tema.CIAN;
            case "PENDIENTE", "PENDIENTE_INSPECCION", "PROGRAMADO", "SOLICITADA", "SOLICITADO" -> Tema.AMBAR;
            case "EN_MANTENIMIENTO", "EN_PRESTAMO", "ABIERTO" -> Tema.MORADO;
            case "DESINCORPORADO", "EXTRAVIADO", "RECHAZADA", "ANULADA", "CANCELADO", "NO_CONFORME" -> Tema.ROJO;
            default -> Tema.SUAVE;
        };
    }
}
