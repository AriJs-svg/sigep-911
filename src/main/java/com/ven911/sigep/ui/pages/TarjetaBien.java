package com.ven911.sigep.ui.pages;

import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.ui.components.Etiqueta;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.components.VisorFoto;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Dinero;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;

/** Tarjeta visual de un bien para el inventario y resultados de busqueda. */
public final class TarjetaBien extends Tarjeta {

    public TarjetaBien(Bien bien, Path foto, Runnable abrir) {
        super(new BorderLayout(0, 10));
        setPreferredSize(new Dimension(288, 318));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        VisorFoto visor = new VisorFoto();
        visor.setPreferredSize(new Dimension(264, 132));
        visor.cargar(foto);
        add(visor, BorderLayout.NORTH);

        JPanel cuerpo = new JPanel();
        cuerpo.setOpaque(false);
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);
        superior.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel codigo = new JLabel(bien.codigoPatrimonial());
        codigo.setFont(Tema.fuente(Font.BOLD, 10));
        codigo.setForeground(Tema.CIAN);
        superior.add(codigo, BorderLayout.WEST);
        superior.add(Etiqueta.estado(bien.estado()), BorderLayout.EAST);
        cuerpo.add(superior);
        cuerpo.add(Box.createVerticalStrut(6));

        JLabel nombre = new JLabel("<html><div style='width:240px'>" + bien.nombre() + "</div></html>");
        nombre.setFont(Tema.fuente(Font.BOLD, 13));
        nombre.setForeground(Tema.TEXTO);
        cuerpo.add(nombre);
        cuerpo.add(Box.createVerticalStrut(3));

        JLabel categoria = new JLabel(bien.categoriaNombre());
        categoria.setFont(Tema.fuente(Font.PLAIN, 10));
        categoria.setForeground(Tema.SUAVE);
        cuerpo.add(categoria);
        cuerpo.add(Box.createVerticalStrut(8));

        cuerpo.add(Paginas.parrafo(bien.ubicacionDescrita() == null ? "Sin ubicacion"
                : bien.ubicacionDescrita(), 260, 28));
        cuerpo.add(Box.createVerticalStrut(2));

        JLabel responsable = new JLabel(bien.responsableUsoNombre() == null
                ? "Sin responsable de uso" : bien.responsableUsoNombre());
        responsable.setFont(Tema.fuente(Font.PLAIN, 10));
        responsable.setForeground(Tema.SUAVE);
        cuerpo.add(responsable);

        add(cuerpo, BorderLayout.CENTER);

        JLabel valor = new JLabel(Dinero.formatear(bien.valorAdquisicion(), bien.moneda()));
        valor.setFont(Tema.fuente(Font.BOLD, 11));
        valor.setForeground(Tema.AZUL);
        add(valor, BorderLayout.SOUTH);

        MouseAdapter clic = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                abrir.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Tema.ACENTO, 1),
                        BorderFactory.createEmptyBorder(11, 11, 11, 11)));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            }
        };
        addMouseListener(clic);
        visor.addMouseListener(clic);
        cuerpo.addMouseListener(clic);
        nombre.addMouseListener(clic);
        codigo.addMouseListener(clic);
    }
}
