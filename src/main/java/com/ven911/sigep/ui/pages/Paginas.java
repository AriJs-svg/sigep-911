package com.ven911.sigep.ui.pages;

import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Etiqueta;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Fechas;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Utilidades compartidas por las paginas. */
public final class Paginas {

    private Paginas() {
    }

    public static Tarjeta barra() {
        Tarjeta barra = new Tarjeta(new FlowLayout(FlowLayout.LEFT, 10, 6));
        barra.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        return barra;
    }

    public static JTextField buscar(int columnas) {
        JTextField campo = Campos.texto("Buscar...", columnas);
        campo.setToolTipText("Buscar por codigo, nombre, serial o responsable");
        campo.setPreferredSize(new Dimension(Math.max(180, Math.min(320, columnas * 14)), 34));
        return campo;
    }

    public static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.fuente(Font.PLAIN, 11));
        etiqueta.setForeground(Tema.SUAVE);
        return etiqueta;
    }

    public static JLabel titulo(String texto, int tamano) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.fuente(Font.BOLD, tamano));
        etiqueta.setForeground(Tema.TEXTO);
        return etiqueta;
    }

    public static JLabel texto(String texto) {
        JLabel etiqueta = new JLabel(texto == null || texto.isBlank() ? "—" : texto);
        etiqueta.setFont(Tema.fuente(Font.PLAIN, 13));
        etiqueta.setForeground(Tema.TEXTO);
        return etiqueta;
    }

    public static JPanel fila(JComponent... componentes) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fila.setOpaque(false);
        for (JComponent componente : componentes) {
            fila.add(componente);
        }
        return fila;
    }

    public static JPanel columna(JComponent... componentes) {
        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        for (JComponent componente : componentes) {
            componente.setAlignmentX(JComponent.LEFT_ALIGNMENT);
            columna.add(componente);
        }
        return columna;
    }

    public static Etiqueta estado(EstadoBien estado) {
        return Etiqueta.estado(estado);
    }

    public static Etiqueta estado(String nombre, String etiqueta) {
        Color color = Errores.colorEstado(nombre);
        if (color == Tema.VERDE) {
            return Etiqueta.exito(etiqueta);
        }
        if (color == Tema.CIAN) {
            return Etiqueta.acento(etiqueta);
        }
        if (color == Tema.AMBAR) {
            return Etiqueta.alerta(etiqueta);
        }
        if (color == Tema.MORADO) {
            return Etiqueta.info(etiqueta);
        }
        if (color == Tema.ROJO) {
            return Etiqueta.peligro(etiqueta);
        }
        return Etiqueta.suave(etiqueta);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "—" : Fechas.visual(fecha);
    }

    public static String fechaHora(LocalDateTime fecha) {
        return fecha == null ? "—" : Fechas.visual(fecha);
    }

    public static javax.swing.JTextArea parrafo(String texto, int ancho, int alto) {
        javax.swing.JTextArea area = new javax.swing.JTextArea(texto == null ? "" : texto);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setBorder(null);
        area.setFont(Tema.fuente(Font.PLAIN, 10));
        area.setForeground(Tema.SUAVE);
        area.setPreferredSize(new Dimension(ancho, alto));
        area.setMaximumSize(new Dimension(ancho, alto));
        return area;
    }

    public static JLabel dato(String clave, String valor) {
        JLabel etiqueta = new JLabel("<html><span style='color:#64748b;font-size:9px'>" + clave
                + "</span><br><span style='color:#1e293b;font-size:11px'>"
                + (valor == null || valor.isBlank() ? "—" : valor) + "</span></html>");
        etiqueta.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 14));
        return etiqueta;
    }

    public static void conectarBusqueda(JTextField campo, Runnable accion) {
        javax.swing.Timer temporizador = new javax.swing.Timer(280, e -> accion.run());
        temporizador.setRepeats(false);
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                temporizador.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                temporizador.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                temporizador.restart();
            }
        });
        campo.addActionListener(e -> accion.run());
    }

    public static JButton accion(String texto, Icono.Tipo icono, Runnable accion) {
        return Botones.secundario(texto, icono, accion);
    }

    public static JPanel sinDatos(String mensaje) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel label = new JLabel(mensaje);
        label.setFont(Tema.fuente(Font.PLAIN, 12));
        label.setForeground(Tema.SUAVE);
        label.setHorizontalAlignment(JLabel.CENTER);
        panel.add(label, BorderLayout.CENTER);
        panel.add(Box.createVerticalStrut(30), BorderLayout.NORTH);
        return panel;
    }

    public static JComponent separador() {
        JPanel linea = new JPanel();
        linea.setBackground(Tema.BORDE);
        linea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        linea.setPreferredSize(new Dimension(1, 1));
        return linea;
    }

    public static JPanel tarjetaFila(JComponent izquierda, JComponent derecha) {
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setOpaque(false);
        fila.add(izquierda, BorderLayout.CENTER);
        fila.add(derecha, BorderLayout.EAST);
        return fila;
    }
}
