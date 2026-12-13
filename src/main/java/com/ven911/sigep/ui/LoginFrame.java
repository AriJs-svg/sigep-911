package com.ven911.sigep.ui;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.exception.AutenticacionException;
import com.ven911.sigep.security.Sesion;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.dialogs.DialogoPassword;
import com.ven911.sigep.ui.theme.Tema;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.List;

/** Pantalla de inicio de sesion con identidad visual VEN 9-1-1. */
public final class LoginFrame extends JFrame {

    private static final Color AZUL_MARINO = new Color(10, 42, 107);
    private static final Color AZUL_TITULO = new Color(11, 42, 102);
    private static final Color AZUL_ICONO = new Color(30, 72, 135);
    private static final Color BLANCO_CAMPO = new Color(255, 255, 255, 235);

    private final ContextoApp contexto;
    private final JTextField usuario = Campos.texto("Usuario", 20);
    private final JPasswordField password = Campos.password(20);
    private final JLabel error = new JLabel(" ", SwingConstants.CENTER);
    private final JButton entrar;

    public LoginFrame(ContextoApp contexto) {
        super("VEN 9-1-1 · Sistema de Gestión de Bienes");
        this.contexto = contexto;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 720);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        setIconImage(cargarImagen("/imagenes/logo-ven911.png"));

        PanelFondo fondo = new PanelFondo("/imagenes/fondo-login.png");
        fondo.setLayout(new GridBagLayout());
        setContentPane(fondo);

        PanelCristal tarjeta = new PanelCristal();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(24, 42, 22, 42));
        tarjeta.setPreferredSize(new Dimension(430, 570));
        tarjeta.setMaximumSize(new Dimension(430, 570));

        JLabel logo = new JLabel();
        Image imagenLogo = cargarImagen("/imagenes/logo-ven911.png");
        if (imagenLogo != null) {
            logo.setIcon(escalarImagen(imagenLogo, 104, 132));
        } else {
            logo.setIcon(new Icono(Icono.Tipo.ESCUDO, 54, AZUL_MARINO));
        }
        logo.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(logo);
        tarjeta.add(Box.createVerticalStrut(8));

        JLabel titulo = new JLabel("VEN 9-1-1");
        titulo.setFont(Tema.fuente(Font.BOLD, 30));
        titulo.setForeground(AZUL_TITULO);
        titulo.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(titulo);
        tarjeta.add(Box.createVerticalStrut(2));

        JLabel subtitulo = new JLabel("Sistema de Gestión de Bienes");
        subtitulo.setFont(Tema.fuente(Font.BOLD, 16));
        subtitulo.setForeground(AZUL_TITULO);
        subtitulo.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(subtitulo);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(barraTricolor());
        tarjeta.add(Box.createVerticalStrut(24));

        usuario.putClientProperty("JTextField.placeholderText", "Usuario");
        password.putClientProperty("JTextField.placeholderText", "Contraseña");
        usuario.getAccessibleContext().setAccessibleName("Usuario");
        password.getAccessibleContext().setAccessibleName("Contraseña");

        CampoLogin campoUsuario = new CampoLogin(usuario, Icono.Tipo.PERSONA, false);
        campoUsuario.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(campoUsuario);
        tarjeta.add(Box.createVerticalStrut(14));

        CampoLogin campoPassword = new CampoLogin(password, Icono.Tipo.CANDADO, true);
        campoPassword.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(campoPassword);
        tarjeta.add(Box.createVerticalStrut(8));

        error.setForeground(Tema.ROJO);
        error.setFont(Tema.fuente(Font.PLAIN, 11));
        error.setMaximumSize(new Dimension(340, 18));
        error.setPreferredSize(new Dimension(340, 18));
        error.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(error);
        tarjeta.add(Box.createVerticalStrut(10));

        entrar = Botones.crear("Iniciar Sesión", Icono.Tipo.SALIR, AZUL_MARINO, Color.WHITE, null,
                this::autenticar);
        entrar.setFont(Tema.fuente(Font.BOLD, 15));
        entrar.setMaximumSize(new Dimension(340, 50));
        entrar.setPreferredSize(new Dimension(340, 50));
        entrar.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(entrar);
        tarjeta.add(Box.createVerticalStrut(7));

        JButton registrar = new JButton("¿No tiene cuenta? Regístrese");
        registrar.setFont(Tema.fuente(Font.PLAIN, 11));
        registrar.setForeground(AZUL_TITULO);
        registrar.setContentAreaFilled(false);
        registrar.setBorderPainted(false);
        registrar.setFocusPainted(false);
        registrar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        registrar.setAlignmentX(CENTER_ALIGNMENT);
        registrar.addActionListener(e -> abrirRegistro());
        tarjeta.add(registrar);

        tarjeta.add(Box.createVerticalGlue());
        tarjeta.add(pieAcceso());
        tarjeta.add(Box.createVerticalStrut(4));

        GridBagConstraints centro = new GridBagConstraints();
        centro.gridx = 0;
        centro.gridy = 0;
        centro.anchor = GridBagConstraints.CENTER;
        fondo.add(tarjeta, centro);

        getRootPane().setDefaultButton(entrar);
        password.addActionListener(e -> autenticar());
        SwingUtilities.invokeLater(usuario::requestFocusInWindow);
    }

    private void abrirRegistro() {
        JDialog dialogo = new JDialog(this, "Registro de usuario", true);
        dialogo.setSize(500, 650);
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);

        PanelFondo fondo = new PanelFondo("/imagenes/fondo-login.png");
        fondo.setLayout(new GridBagLayout());
        PanelCristal tarjeta = new PanelCristal();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(18, 34, 16, 34));
        tarjeta.setPreferredSize(new Dimension(450, 610));
        tarjeta.setMaximumSize(new Dimension(450, 610));

        JLabel logo = new JLabel();
        Image imagenLogo = cargarImagen("/imagenes/logo-ven911.png");
        if (imagenLogo != null) {
            logo.setIcon(escalarImagen(imagenLogo, 48, 60));
        } else {
            logo.setIcon(new Icono(Icono.Tipo.ESCUDO, 40, AZUL_MARINO));
        }
        logo.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(logo);
        tarjeta.add(Box.createVerticalStrut(4));

        JLabel titulo = new JLabel("Crear cuenta");
        titulo.setFont(Tema.fuente(Font.BOLD, 22));
        titulo.setForeground(AZUL_TITULO);
        titulo.setAlignmentX(CENTER_ALIGNMENT);
        titulo.setPreferredSize(new Dimension(302, 30));
        titulo.setMaximumSize(new Dimension(302, 30));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        tarjeta.add(titulo);
        tarjeta.add(Box.createVerticalStrut(1));

        JLabel subtitulo = new JLabel("Registro de usuario institucional");
        subtitulo.setFont(Tema.fuente(Font.PLAIN, 12));
        subtitulo.setForeground(AZUL_TITULO);
        subtitulo.setAlignmentX(CENTER_ALIGNMENT);
        subtitulo.setPreferredSize(new Dimension(302, 16));
        subtitulo.setMaximumSize(new Dimension(302, 16));
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);
        tarjeta.add(subtitulo);
        tarjeta.add(Box.createVerticalStrut(7));
        tarjeta.add(barraTricolor());
        tarjeta.add(Box.createVerticalStrut(10));

        JTextField nombreCompleto = Campos.texto("Nombre y apellido", 20);
        JTextField usuarioRegistro = Campos.texto("Usuario", 20);
        JPasswordField claveRegistro = Campos.password(20);
        JPasswordField confirmacionRegistro = Campos.password(20);
        Campos.Selector<Rol> roles = Campos.selector(List.of(Rol.values()), Rol::etiqueta);
        for (JComponent campo : new JComponent[]{nombreCompleto, usuarioRegistro, roles,
                claveRegistro, confirmacionRegistro}) {
            campo.setAlignmentX(LEFT_ALIGNMENT);
            campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        }
        roles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        tarjeta.add(campoRegistro("Nombre completo", nombreCompleto));
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(campoRegistro("Identificador de usuario", usuarioRegistro));
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(campoRegistro("Rol de acceso", roles));
        JLabel ayudaRol = new JLabel("<html>Administrador: acceso total · Jefe: gestión operativa.<br>Asistente: consulta y gestión básica.</html>");
        ayudaRol.setFont(Tema.fuente(Font.PLAIN, 9));
        ayudaRol.setForeground(new Color(66, 93, 124));
        ayudaRol.setAlignmentX(LEFT_ALIGNMENT);
        ayudaRol.setMaximumSize(new Dimension(380, 30));
        tarjeta.add(ayudaRol);
        tarjeta.add(Box.createVerticalStrut(4));
        tarjeta.add(campoRegistro("Contraseña", claveRegistro));
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(campoRegistro("Confirmar contraseña", confirmacionRegistro));
        tarjeta.add(Box.createVerticalStrut(3));

        JLabel requisitos = new JLabel("<html>Mínimo 10 caracteres con mayúscula, minúscula, número y símbolo.</html>");
        requisitos.setFont(Tema.fuente(Font.PLAIN, 9));
        requisitos.setForeground(new Color(66, 93, 124));
        requisitos.setAlignmentX(LEFT_ALIGNMENT);
        requisitos.setMaximumSize(new Dimension(380, 26));
        tarjeta.add(requisitos);
        tarjeta.add(Box.createVerticalStrut(4));

        JLabel errorRegistro = new JLabel(" ", SwingConstants.CENTER);
        errorRegistro.setForeground(Tema.ROJO);
        errorRegistro.setFont(Tema.fuente(Font.PLAIN, 10));
        errorRegistro.setAlignmentX(CENTER_ALIGNMENT);
        errorRegistro.setMaximumSize(new Dimension(380, 22));
        errorRegistro.setPreferredSize(new Dimension(380, 22));
        tarjeta.add(errorRegistro);
        tarjeta.add(Box.createVerticalStrut(4));

        JButton registrar = Botones.crear("Registrar usuario", Icono.Tipo.CHECK, AZUL_MARINO,
                Color.WHITE, null, () -> {
                    String login = Campos.texto(usuarioRegistro);
                    String clave = new String(claveRegistro.getPassword());
                    try {
                        contexto.usuarios().registrarDesdeLogin(login, Campos.texto(nombreCompleto),
                                roles.valor(), clave, new String(confirmacionRegistro.getPassword()));
                        dialogo.dispose();
                        this.usuario.setText(login);
                        password.setText(clave);
                        autenticar();
                    } catch (RuntimeException e) {
                        errorRegistro.setText(e.getMessage());
                    }
                });
        registrar.setFont(Tema.fuente(Font.BOLD, 13));
        registrar.setAlignmentX(CENTER_ALIGNMENT);
        registrar.setMaximumSize(new Dimension(340, 42));
        registrar.setPreferredSize(new Dimension(340, 42));
        tarjeta.add(registrar);
        tarjeta.add(Box.createVerticalStrut(5));

        JButton volver = new JButton("Volver al inicio de sesión");
        volver.setFont(Tema.fuente(Font.PLAIN, 10));
        volver.setForeground(AZUL_TITULO);
        volver.setContentAreaFilled(false);
        volver.setBorderPainted(false);
        volver.setFocusPainted(false);
        volver.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        volver.setAlignmentX(CENTER_ALIGNMENT);
        volver.addActionListener(e -> dialogo.dispose());
        tarjeta.add(volver);

        GridBagConstraints centro = new GridBagConstraints();
        centro.gridx = 0;
        centro.gridy = 0;
        centro.anchor = GridBagConstraints.CENTER;
        fondo.add(tarjeta, centro);
        dialogo.setContentPane(fondo);
        dialogo.getRootPane().setDefaultButton(registrar);
        dialogo.setVisible(true);
    }

    private static JPanel campoRegistro(String etiqueta, JComponent campo) {
        JPanel bloque = new JPanel();
        bloque.setOpaque(false);
        bloque.setLayout(new BoxLayout(bloque, BoxLayout.Y_AXIS));
        bloque.setAlignmentX(LEFT_ALIGNMENT);
        bloque.setPreferredSize(new Dimension(380, 52));
        bloque.setMinimumSize(new Dimension(380, 52));
        bloque.setMaximumSize(new Dimension(380, 52));
        JLabel titulo = new JLabel(etiqueta);
        titulo.setFont(Tema.fuente(Font.BOLD, 10));
        titulo.setForeground(AZUL_TITULO);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        bloque.add(titulo);
        bloque.add(Box.createVerticalStrut(3));
        campo.setAlignmentX(LEFT_ALIGNMENT);
        campo.setPreferredSize(new Dimension(380, 34));
        campo.setMinimumSize(new Dimension(380, 34));
        campo.setMaximumSize(new Dimension(380, 34));
        bloque.add(campo);
        return bloque;
    }

    private void autenticar() {
        error.setText(" ");
        entrar.setEnabled(false);
        try {
            Sesion sesion = contexto.autenticacion().iniciarSesion(Campos.texto(usuario), Campos.texto(password));
            PrincipalFrame principal = new PrincipalFrame(contexto);
            principal.setVisible(true);
            dispose();
            if (sesion.usuario().debeCambiarPassword()) {
                boolean actualizada = DialogoPassword.cambiar(principal, contexto, true);
                if (!actualizada) {
                    principal.cerrarSesion();
                }
            }
        } catch (AutenticacionException e) {
            error.setText(e.getMessage());
            password.selectAll();
            password.requestFocusInWindow();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        } finally {
            entrar.setEnabled(true);
        }
    }

    private static JPanel barraTricolor() {
        JPanel barra = new JPanel();
        barra.setOpaque(false);
        barra.setLayout(new BoxLayout(barra, BoxLayout.X_AXIS));
        barra.setMaximumSize(new Dimension(214, 4));
        barra.setPreferredSize(new Dimension(214, 4));
        barra.setAlignmentX(CENTER_ALIGNMENT);
        barra.add(segmento(new Color(255, 209, 0)));
        barra.add(segmento(new Color(0, 51, 160)));
        barra.add(segmento(new Color(239, 51, 64)));
        return barra;
    }

    private static JPanel segmento(Color color) {
        JPanel segmento = new JPanel();
        segmento.setBackground(color);
        segmento.setPreferredSize(new Dimension(72, 4));
        segmento.setMaximumSize(new Dimension(72, 4));
        return segmento;
    }

    private static JPanel pieAcceso() {
        JPanel pie = new JPanel();
        pie.setOpaque(false);
        pie.setLayout(new BoxLayout(pie, BoxLayout.X_AXIS));
        pie.setMaximumSize(new Dimension(340, 24));
        pie.setPreferredSize(new Dimension(340, 24));
        pie.setAlignmentX(CENTER_ALIGNMENT);
        pie.add(linea());
        pie.add(Box.createHorizontalStrut(9));
        JLabel escudo = new JLabel(new Icono(Icono.Tipo.ESCUDO, 16, AZUL_MARINO));
        pie.add(escudo);
        pie.add(Box.createHorizontalStrut(7));
        JLabel texto = new JLabel("Acceso exclusivo para personal autorizado");
        texto.setFont(Tema.fuente(Font.BOLD, 10));
        texto.setForeground(AZUL_TITULO);
        pie.add(texto);
        pie.add(Box.createHorizontalStrut(9));
        pie.add(linea());
        return pie;
    }

    private static JPanel linea() {
        JPanel linea = new JPanel();
        linea.setBackground(new Color(70, 108, 160, 90));
        linea.setMaximumSize(new Dimension(38, 1));
        linea.setPreferredSize(new Dimension(38, 1));
        return linea;
    }

    private static Image cargarImagen(String ruta) {
        URL recurso = LoginFrame.class.getResource(ruta);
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
        double escala = Math.min((double) maxAncho / imagen.getWidth(null),
                (double) maxAlto / imagen.getHeight(null));
        int ancho = Math.max(1, (int) Math.round(imagen.getWidth(null) * escala));
        int alto = Math.max(1, (int) Math.round(imagen.getHeight(null) * escala));
        BufferedImage salida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = salida.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(imagen, 0, 0, ancho, alto, null);
        g2.dispose();
        return new javax.swing.ImageIcon(salida);
    }

    private static final class CampoLogin extends JPanel {

        private final JTextField campo;

        private CampoLogin(JTextField campo, Icono.Tipo icono, boolean contrasena) {
            super(new BorderLayout(8, 0));
            this.campo = campo;
            setOpaque(false);
            setPreferredSize(new Dimension(340, 48));
            setMaximumSize(new Dimension(340, 48));
            setMinimumSize(new Dimension(260, 48));

            JLabel iconoIzquierdo = new JLabel(new Icono(icono, 20, AZUL_ICONO));
            iconoIzquierdo.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 2));
            add(iconoIzquierdo, BorderLayout.WEST);

            campo.setOpaque(false);
            campo.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
            campo.setFont(Tema.fuente(Font.PLAIN, 15));
            campo.setForeground(AZUL_TITULO);
            campo.setCaretColor(AZUL_MARINO);
            add(campo, BorderLayout.CENTER);

            if (contrasena && campo instanceof JPasswordField passwordField) {
                char eco = passwordField.getEchoChar();
                JButton ojo = new JButton(new Icono(Icono.Tipo.OJO_CERRADO, 19, AZUL_ICONO));
                ojo.setToolTipText("Mostrar contraseña");
                ojo.getAccessibleContext().setAccessibleName("Mostrar u ocultar contraseña");
                ojo.setPreferredSize(new Dimension(44, 44));
                ojo.setBorder(BorderFactory.createEmptyBorder());
                ojo.setContentAreaFilled(false);
                ojo.setFocusPainted(false);
                ojo.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
                ojo.addActionListener(e -> {
                    boolean visible = passwordField.getEchoChar() == 0;
                    passwordField.setEchoChar(visible ? eco : (char) 0);
                    ojo.setIcon(new Icono(visible ? Icono.Tipo.OJO_CERRADO : Icono.Tipo.OJO,
                            19, AZUL_ICONO));
                    ojo.setToolTipText(visible ? "Mostrar contraseña" : "Ocultar contraseña");
                    passwordField.requestFocusInWindow();
                });
                add(ojo, BorderLayout.EAST);
            }

            campo.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    campo.requestFocusInWindow();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int ancho = getWidth();
            int alto = getHeight();
            g2.setColor(BLANCO_CAMPO);
            g2.fill(new RoundRectangle2D.Double(1, 1, ancho - 2, alto - 2, 15, 15));
            g2.setColor(campo.isFocusOwner() ? AZUL_MARINO : new Color(167, 190, 216));
            g2.setStroke(new BasicStroke(campo.isFocusOwner() ? 1.6f : 1f));
            g2.draw(new RoundRectangle2D.Double(1, 1, ancho - 2, alto - 2, 15, 15));
            g2.dispose();
        }
    }

    private static final class PanelCristal extends JPanel {

        private PanelCristal() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int ancho = getWidth();
            int alto = getHeight();
            for (int i = 8; i > 0; i--) {
                g2.setColor(new Color(0, 18, 48, 5));
                g2.fillRoundRect(2, i + 2, ancho - 4, alto - i - 3, 30, 30);
            }
            g2.setColor(new Color(241, 248, 255, 218));
            g2.fillRoundRect(0, 0, ancho - 1, alto - 1, 30, 30);
            g2.setColor(new Color(255, 255, 255, 175));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, ancho - 1, alto - 1, 30, 30);
            g2.dispose();
        }
    }

    private static final class PanelFondo extends JPanel {

        private final Image imagen;
        private BufferedImage escalada;
        private int anchoEscalada;
        private int altoEscalada;

        private PanelFondo(String ruta) {
            imagen = cargarImagen(ruta);
            setOpaque(true);
            setBackground(new Color(3, 24, 50));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int ancho = getWidth();
            int alto = getHeight();
            if (imagen != null && ancho > 0 && alto > 0) {
                if (escalada == null || anchoEscalada != ancho || altoEscalada != alto) {
                    double escala = Math.max((double) ancho / imagen.getWidth(null),
                            (double) alto / imagen.getHeight(null));
                    anchoEscalada = Math.max(1, (int) Math.round(imagen.getWidth(null) * escala));
                    altoEscalada = Math.max(1, (int) Math.round(imagen.getHeight(null) * escala));
                    escalada = new BufferedImage(anchoEscalada, altoEscalada, BufferedImage.TYPE_INT_RGB);
                    Graphics2D gi = escalada.createGraphics();
                    gi.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    gi.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    gi.drawImage(imagen, 0, 0, anchoEscalada, altoEscalada, null);
                    gi.dispose();
                }
                g2.drawImage(escalada, (ancho - anchoEscalada) / 2, (alto - altoEscalada) / 2, null);
            }
            g2.setPaint(new GradientPaint(0, 0, new Color(2, 22, 54, 70),
                    ancho, alto, new Color(2, 15, 38, 125)));
            g2.fillRect(0, 0, ancho, alto);
            g2.dispose();
        }
    }
}
