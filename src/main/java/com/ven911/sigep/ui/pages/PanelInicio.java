package com.ven911.sigep.ui.pages;

import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.theme.Tema;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

/** Pantalla principal con acceso a los modulos del sistema. */
public final class PanelInicio extends JPanel {

    private static final Color AZUL_NOCHE = new Color(5, 25, 58);
    private static final Color AZUL_TARJETA = new Color(247, 251, 255, 236);
    private static final Color AZUL_BORDE = new Color(164, 195, 224, 190);
    private static final Color TEXTO_TARJETA = new Color(13, 42, 82);

    private final Navegador nav;
    private final Runnable cerrarSesion;
    private final Image fondo;
    private BufferedImage fondoEscalado;
    private int anchoFondo;
    private int altoFondo;

    public PanelInicio(Navegador nav, Runnable cerrarSesion) {
        super(new BorderLayout());
        this.nav = nav;
        this.cerrarSesion = cerrarSesion;
        this.fondo = cargarImagen("/imagenes/fondo-login.png");
        setOpaque(true);
        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(crearCuerpo(), BorderLayout.CENTER);
        add(crearPie(), BorderLayout.SOUTH);
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createEmptyBorder(18, 30, 0, 30));

        JLabel sesion = new JLabel("Sesion iniciada como " + SesionActual.actual().usuario().nombreCompleto());
        sesion.setFont(Tema.fuente(Font.PLAIN, 11));
        sesion.setForeground(new Color(222, 237, 249));
        barra.add(sesion, BorderLayout.WEST);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.X_AXIS));
        JLabel rol = new JLabel(SesionActual.actual().rol().etiqueta());
        rol.setFont(Tema.fuente(Font.BOLD, 10));
        rol.setForeground(new Color(196, 235, 232));
        derecha.add(rol);
        derecha.add(Box.createHorizontalStrut(18));
        JButton salir = new JButton("Cerrar sesion", new Icono(Icono.Tipo.SALIR, 16, Color.WHITE));
        salir.setFont(Tema.fuente(Font.PLAIN, 11));
        salir.setForeground(Color.WHITE);
        salir.setContentAreaFilled(false);
        salir.setBorderPainted(false);
        salir.setFocusPainted(false);
        salir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        salir.addActionListener(e -> cerrarSesion.run());
        derecha.add(salir);
        barra.add(derecha, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new GridBagLayout());
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(2, 38, 8, 38));

        JPanel bloque = new JPanel();
        bloque.setOpaque(false);
        bloque.setLayout(new BoxLayout(bloque, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel();
        if (fondo != null) {
            logo.setIcon(escalarImagen(cargarImagen("/imagenes/logo-ven911.png"), 82, 104));
        } else {
            logo.setIcon(new Icono(Icono.Tipo.ESCUDO, 54, Color.WHITE));
        }
        logo.setAlignmentX(CENTER_ALIGNMENT);
        bloque.add(logo);
        bloque.add(Box.createVerticalStrut(4));

        JLabel titulo = new JLabel("Sistema de Gestion de Bienes");
        titulo.setFont(Tema.fuente(Font.BOLD, 24));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(CENTER_ALIGNMENT);
        bloque.add(titulo);
        bloque.add(Box.createVerticalStrut(4));

        JLabel subtitulo = new JLabel("Coordinacion Regional de Bienes · VEN 9-1-1 Lara");
        subtitulo.setFont(Tema.fuente(Font.PLAIN, 12));
        subtitulo.setForeground(new Color(213, 234, 249));
        subtitulo.setAlignmentX(CENTER_ALIGNMENT);
        bloque.add(subtitulo);
        bloque.add(Box.createVerticalStrut(9));
        bloque.add(barraTricolor());
        bloque.add(Box.createVerticalStrut(22));

        JPanel grilla = new JPanel(new GridLayout(2, 3, 16, 16));
        grilla.setOpaque(false);
        grilla.setAlignmentX(CENTER_ALIGNMENT);
        grilla.setMaximumSize(new Dimension(1000, 340));
        grilla.setPreferredSize(new Dimension(1000, 340));
        grilla.add(tarjeta("Bienes", "Inventario, registro y catalogo de bienes.",
                Icono.Tipo.CAJA, "inventario"));
        grilla.add(tarjeta("Asignaciones y movimientos",
                "Entregas, responsables, traslados,<br>prestamos y devoluciones.",
                Icono.Tipo.DOCUMENTO, "asignaciones"));
        grilla.add(tarjeta("Mantenimiento e inspecciones",
                "Control del estado fisico y conservacion de los bienes.",
                Icono.Tipo.HERRAMIENTA, "mantenimiento"));
        grilla.add(tarjeta("Documentacion", "Documentos, expedientes y archivos institucionales.",
                Icono.Tipo.DOCUMENTO, "documentos"));
        grilla.add(tarjeta("Reportes", "Inventarios, movimientos, estados y exportacion PDF.",
                Icono.Tipo.GRAFICO, "reportes-inventario"));
        grilla.add(tarjeta("Administracion",
                "Usuarios, roles, permisos, alertas y respaldos.",
                Icono.Tipo.LLAVE, destinoAdministracion()));
        bloque.add(grilla);

        GridBagConstraints centro = new GridBagConstraints();
        centro.gridx = 0;
        centro.gridy = 0;
        centro.anchor = GridBagConstraints.CENTER;
        cuerpo.add(bloque, centro);
        return cuerpo;
    }

    private JPanel crearPie() {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(0, 30, 14, 30));
        JLabel institucional = new JLabel("VEN 9-1-1 · Lara, Venezuela");
        institucional.setFont(Tema.fuente(Font.PLAIN, 10));
        institucional.setForeground(new Color(203, 226, 244));
        pie.add(institucional, BorderLayout.WEST);
        JLabel nota = new JLabel("Gestion interna de bienes institucionales", SwingConstants.RIGHT);
        nota.setFont(Tema.fuente(Font.PLAIN, 10));
        nota.setForeground(new Color(203, 226, 244));
        pie.add(nota, BorderLayout.EAST);
        return pie;
    }

    private TarjetaModulo tarjeta(String titulo, String detalle, Icono.Tipo icono, String destino) {
        TarjetaModulo tarjeta = new TarjetaModulo(titulo, detalle, icono);
        tarjeta.alHacerClic(() -> nav.mostrar(destino));
        return tarjeta;
    }

    private String destinoAdministracion() {
        if (SesionActual.actual().puede(Permiso.USUARIOS_ADMINISTRAR)) {
            return "usuarios";
        }
        if (SesionActual.actual().puede(Permiso.CONFIGURACION_VER)) {
            return "configuracion";
        }
        if (SesionActual.actual().puede(Permiso.DASHBOARD_VER)) {
            return "alertas";
        }
        if (SesionActual.actual().puede(Permiso.PERSONAS_VER)) {
            return "personas";
        }
        if (SesionActual.actual().puede(Permiso.UBICACIONES_VER)) {
            return "ubicaciones";
        }
        return "configuracion";
    }

    private static JPanel barraTricolor() {
        JPanel barra = new JPanel();
        barra.setOpaque(false);
        barra.setLayout(new BoxLayout(barra, BoxLayout.X_AXIS));
        barra.setMaximumSize(new Dimension(220, 4));
        barra.setPreferredSize(new Dimension(220, 4));
        barra.setAlignmentX(CENTER_ALIGNMENT);
        for (Color color : new Color[]{new Color(255, 209, 0), new Color(0, 51, 160),
                new Color(239, 51, 64)}) {
            JPanel segmento = new JPanel();
            segmento.setBackground(color);
            segmento.setPreferredSize(new Dimension(73, 4));
            segmento.setMaximumSize(new Dimension(73, 4));
            barra.add(segmento);
        }
        return barra;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        int ancho = getWidth();
        int alto = getHeight();
        if (fondo != null && ancho > 0 && alto > 0) {
            if (fondoEscalado == null || anchoFondo != ancho || altoFondo != alto) {
                double escala = Math.max((double) ancho / fondo.getWidth(null),
                        (double) alto / fondo.getHeight(null));
                anchoFondo = Math.max(1, (int) Math.round(fondo.getWidth(null) * escala));
                altoFondo = Math.max(1, (int) Math.round(fondo.getHeight(null) * escala));
                fondoEscalado = new BufferedImage(anchoFondo, altoFondo, BufferedImage.TYPE_INT_RGB);
                Graphics2D gi = fondoEscalado.createGraphics();
                gi.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                gi.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                gi.drawImage(fondo, 0, 0, anchoFondo, altoFondo, null);
                gi.dispose();
            }
            g2.drawImage(fondoEscalado, (ancho - anchoFondo) / 2, (alto - altoFondo) / 2, null);
        } else {
            g2.setColor(AZUL_NOCHE);
            g2.fillRect(0, 0, ancho, alto);
        }
        g2.setPaint(new GradientPaint(0, 0, new Color(3, 20, 52, 112),
                ancho, alto, new Color(3, 18, 45, 178)));
        g2.fillRect(0, 0, ancho, alto);
        g2.dispose();
    }

    private static Image cargarImagen(String ruta) {
        URL recurso = PanelInicio.class.getResource(ruta);
        if (recurso == null) {
            return null;
        }
        try {
            return ImageIO.read(recurso);
        } catch (IOException e) {
            return null;
        }
    }

    private static javax.swing.ImageIcon escalarImagen(Image imagen, int maxAncho, int maxAlto) {
        if (imagen == null) {
            return null;
        }
        double escala = Math.min((double) maxAncho / imagen.getWidth(null),
                (double) maxAlto / imagen.getHeight(null));
        int ancho = Math.max(1, (int) Math.round(imagen.getWidth(null) * escala));
        int alto = Math.max(1, (int) Math.round(imagen.getHeight(null) * escala));
        BufferedImage salida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = salida.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(imagen, 0, 0, ancho, alto, null);
        g2.dispose();
        return new javax.swing.ImageIcon(salida);
    }

    private static final class TarjetaModulo extends JPanel {

        private final Color fondoNormal = AZUL_TARJETA;
        private final Color fondoHover = new Color(255, 255, 255, 250);
        private Color fondoActual = fondoNormal;
        private Runnable accion;
        private boolean hover;

        private TarjetaModulo(String titulo, String detalle, Icono.Tipo icono) {
            super(new BorderLayout(12, 8));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(300, 150));
            setMaximumSize(new Dimension(340, 160));

            JPanel superior = new JPanel(new BorderLayout(10, 0));
            superior.setOpaque(false);
            JLabel iconoLabel = new JLabel(new Icono(icono, 25, new Color(20, 65, 114)));
            iconoLabel.setPreferredSize(new Dimension(42, 42));
            iconoLabel.setHorizontalAlignment(SwingConstants.CENTER);
            iconoLabel.setOpaque(false);
            superior.add(iconoLabel, BorderLayout.WEST);
            JLabel tituloLabel = new JLabel("<html><div style='width:245px'>" + titulo + "</div></html>");
            tituloLabel.setFont(Tema.fuente(Font.BOLD, 13));
            tituloLabel.setForeground(TEXTO_TARJETA);
            superior.add(tituloLabel, BorderLayout.CENTER);
            add(superior, BorderLayout.NORTH);

            JLabel detalleLabel = new JLabel("<html><div style='width:250px'>" + detalle + "</div></html>");
            detalleLabel.setFont(Tema.fuente(Font.PLAIN, 10));
            detalleLabel.setForeground(new Color(66, 93, 124));
            add(detalleLabel, BorderLayout.CENTER);

            JLabel flecha = new JLabel(new Icono(Icono.Tipo.FLECHA, 16, new Color(20, 65, 114)),
                    SwingConstants.RIGHT);
            flecha.setFont(Tema.fuente(Font.BOLD, 10));
            flecha.setForeground(new Color(20, 65, 114));
            add(flecha, BorderLayout.SOUTH);

            MouseAdapter listener = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    fondoActual = fondoHover;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    fondoActual = fondoNormal;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (accion != null) {
                        accion.run();
                    }
                }
            };
            instalar(listener, this);
        }

        private void alHacerClic(Runnable accion) {
            this.accion = accion;
        }

        private void instalar(MouseAdapter listener, java.awt.Component componente) {
            componente.addMouseListener(listener);
            if (componente instanceof java.awt.Container contenedor) {
                for (java.awt.Component hijo : contenedor.getComponents()) {
                    instalar(listener, hijo);
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int ancho = getWidth() - 1;
            int alto = getHeight() - 1;
            g2.setColor(new Color(0, 18, 48, hover ? 48 : 34));
            g2.fill(new RoundRectangle2D.Double(3, 4, ancho - 3, alto - 2, 18, 18));
            g2.setColor(fondoActual);
            g2.fill(new RoundRectangle2D.Double(0, 0, ancho - 3, alto - 4, 18, 18));
            g2.setColor(hover ? new Color(67, 188, 180) : AZUL_BORDE);
            g2.setStroke(new BasicStroke(hover ? 1.8f : 1f));
            g2.draw(new RoundRectangle2D.Double(0, 0, ancho - 3, alto - 4, 18, 18));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
