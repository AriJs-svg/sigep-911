package com.ven911.sigep.ui.components;

import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Fechas;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** Constructores de campos de formulario coherentes con el tema. */
public final class Campos {

    private Campos() {
    }

    public static JTextField texto(int columnas) {
        JTextField campo = new JTextField(columnas);
        preparar(campo);
        return campo;
    }

    public static JTextField texto(String marcador, int columnas) {
        JTextField campo = texto(columnas);
        campo.putClientProperty("JTextField.placeholderText", marcador);
        return campo;
    }

    public static JPasswordField password(int columnas) {
        JPasswordField campo = new JPasswordField(columnas);
        preparar(campo);
        return campo;
    }

    public static JTextArea area(int filas) {
        JTextArea area = new JTextArea(filas, 20);
        area.setFont(Tema.fuente(Font.PLAIN, 13));
        area.setForeground(Tema.TEXTO);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return area;
    }

    public static JScrollPane areaConScroll(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        scroll.getViewport().setBackground(Tema.SUPERFICIE);
        scroll.setPreferredSize(new Dimension(420, 90));
        return scroll;
    }

    public static <T> Selector<T> selector(List<T> items, Function<T, String> etiqueta) {
        return new Selector<>(items, etiqueta, false, "Seleccione");
    }

    public static <T> Selector<T> selectorOpcional(List<T> items, Function<T, String> etiqueta,
                                                   String etiquetaVacio) {
        return new Selector<>(items, etiqueta, true, etiquetaVacio);
    }

    public static void preparar(JTextField campo) {
        campo.setFont(Tema.fuente(Font.PLAIN, 13));
        campo.setForeground(Tema.TEXTO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        campo.setPreferredSize(new Dimension(180, 34));
    }

    public static String texto(JTextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    public static String texto(JTextArea campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    public static String texto(JPasswordField campo) {
        return new String(campo.getPassword());
    }

    public static LocalDate leerFecha(JTextField campo, String nombre) {
        String valor = texto(campo);
        if (valor.isEmpty()) {
            return null;
        }
        LocalDate fecha = Fechas.aFecha(valor);
        if (fecha == null) {
            try {
                fecha = LocalDate.parse(valor, java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (Exception e) {
                throw new ValidacionException(nombre, "Use una fecha valida con formato dd/mm/aaaa");
            }
        }
        return fecha;
    }

    public static LocalDate fechaRequerida(JTextField campo, String nombre) {
        LocalDate fecha = leerFecha(campo, nombre);
        if (fecha == null) {
            throw new ValidacionException(nombre, "Debe indicar " + nombre);
        }
        return fecha;
    }

    public static BigDecimal leerDecimal(JTextField campo, String nombre) {
        String valor = texto(campo);
        if (valor.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(valor.replace(".", "").replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacionException(nombre, "El valor de " + nombre + " no es numerico");
        }
    }

    public static BigDecimal decimalRequerido(JTextField campo, String nombre) {
        BigDecimal valor = leerDecimal(campo, nombre);
        if (valor == null) {
            throw new ValidacionException(nombre, "Debe indicar " + nombre);
        }
        return valor;
    }

    public static JComponent fila(JComponent... componentes) {
        javax.swing.JPanel fila = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        fila.setOpaque(false);
        for (JComponent componente : componentes) {
            fila.add(componente);
        }
        return fila;
    }

    public static final class Selector<T> extends JComboBox<T> {

        private final Function<T, String> etiqueta;
        private final boolean opcional;
        private final String etiquetaVacio;

        private Selector(List<T> items, Function<T, String> etiqueta, boolean opcional, String etiquetaVacio) {
            super();
            this.etiqueta = etiqueta;
            this.opcional = opcional;
            this.etiquetaVacio = etiquetaVacio;
            setFont(Tema.fuente(Font.PLAIN, 13));
            setPreferredSize(new Dimension(180, 34));
            setRenderer(new Renderer());
            recargar(items);
        }

        public void recargar(List<T> items) {
            T seleccionado = (T) getSelectedItem();
            DefaultComboBoxModelCompat<T> modelo = new DefaultComboBoxModelCompat<>();
            if (opcional) {
                modelo.addElement(null);
            }
            for (T item : items) {
                modelo.addElement(item);
            }
            setModel(modelo);
            if (seleccionado != null && items.contains(seleccionado)) {
                setSelectedItem(seleccionado);
            } else if (!opcional && !items.isEmpty()) {
                setSelectedIndex(0);
            } else {
                setSelectedIndex(0);
            }
        }

        public T valor() {
            return (T) getSelectedItem();
        }

        public Optional<T> opcional() {
            return Optional.ofNullable(valor());
        }

        public void seleccionar(T valor) {
            if (valor == null && opcional) {
                setSelectedIndex(0);
                return;
            }
            for (int i = 0; i < getItemCount(); i++) {
                if (java.util.Objects.equals(getItemAt(i), valor)) {
                    setSelectedIndex(i);
                    return;
                }
            }
        }

        private final class Renderer extends DefaultListCellRenderer {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
                                                          boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value == null) {
                    setText(etiquetaVacio);
                    if (!selected) {
                        setForeground(Tema.SUAVE);
                    }
                } else {
                    setText(etiqueta.apply((T) value));
                }
                return this;
            }
        }
    }

    private static final class DefaultComboBoxModelCompat<T> extends javax.swing.DefaultComboBoxModel<T> {
    }
}
