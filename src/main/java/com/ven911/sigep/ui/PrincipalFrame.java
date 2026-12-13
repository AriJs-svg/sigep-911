package com.ven911.sigep.ui;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Etiqueta;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.dialogs.DialogoPassword;
import com.ven911.sigep.ui.pages.PanelAlertas;
import com.ven911.sigep.ui.pages.PanelAsignaciones;
import com.ven911.sigep.ui.pages.PanelAuditoria;
import com.ven911.sigep.ui.pages.PanelBienForm;
import com.ven911.sigep.ui.pages.PanelCatalogos;
import com.ven911.sigep.ui.pages.PanelConfiguracion;
import com.ven911.sigep.ui.pages.PanelDocumentos;
import com.ven911.sigep.ui.pages.PanelInicio;
import com.ven911.sigep.ui.pages.PanelDesincorporaciones;
import com.ven911.sigep.ui.pages.PanelExpedientes;
import com.ven911.sigep.ui.pages.PanelFichaBien;
import com.ven911.sigep.ui.pages.PanelInspecciones;
import com.ven911.sigep.ui.pages.PanelInventario;
import com.ven911.sigep.ui.pages.PanelMantenimiento;
import com.ven911.sigep.ui.pages.PanelMovimientos;
import com.ven911.sigep.ui.pages.PanelPersonas;
import com.ven911.sigep.ui.pages.PanelPrestamos;
import com.ven911.sigep.ui.pages.PanelReportes;
import com.ven911.sigep.ui.pages.PanelUbicaciones;
import com.ven911.sigep.ui.pages.PanelUsuarios;
import com.ven911.sigep.ui.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Ventana principal: barra lateral, cabecera y area de contenido. */
public final class PrincipalFrame extends JFrame implements Navegador {

    private final ContextoApp contexto;
    private final JPanel lateral;
    private JComponent cabecera;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final Map<String, JComponent> paginas = new HashMap<>();
    private final Deque<String> historial = new ArrayDeque<>();
    private final List<BotonNav> botonesNav = new ArrayList<>();
    private final JLabel titulo = new JLabel("Inicio");
    private final JLabel subtitulo = new JLabel(" ");
    private final JButton atras;
    private String actual = "inicio";
    private Modulo moduloActual;

    public PrincipalFrame(ContextoApp contexto) {
        super("VEN 9-1-1 · Sistema de Gestión de Bienes");
        this.contexto = contexto;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1360, 860);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.FONDO);
        atras = Botones.fantasma("Atras", Icono.Tipo.ATRAS, this::volver);

        lateral = new PanelLateral();
        configurarLateral();
        add(lateral, BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        cabecera = crearCabecera();
        centro.add(cabecera, BorderLayout.NORTH);
        contenido.setOpaque(false);
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 24, 22, 24));
        centro.add(contenido, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        mostrar("inicio");

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarSesion();
            }
        });
    }

    private void configurarLateral() {
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setPreferredSize(new Dimension(252, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(16, 14, 18, 14));
    }

    private void actualizarLateral() {
        lateral.removeAll();
        botonesNav.clear();
        if (moduloActual == null || moduloActual == Modulo.INICIO) {
            lateral.setVisible(false);
            return;
        }
        lateral.setVisible(true);
        lateral.add(marca());
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(nav("inicio", "Inicio", Icono.Tipo.CASA, null));
        lateral.add(Box.createVerticalStrut(14));
        lateral.add(seccion(moduloActual.etiqueta().toUpperCase()));
        for (Opcion opcion : opciones(moduloActual)) {
            if (SesionActual.actual().puede(opcion.permiso())) {
                lateral.add(nav(opcion.clave(), opcion.texto(), opcion.icono(), opcion.permiso()));
            }
        }
        lateral.add(Box.createVerticalGlue());
        lateral.add(usuario());
        lateral.revalidate();
        lateral.repaint();
    }

    private JPanel marca() {
        JPanel marca = new JPanel();
        marca.setOpaque(false);
        marca.setLayout(new BoxLayout(marca, BoxLayout.X_AXIS));
        marca.setAlignmentX(LEFT_ALIGNMENT);
        marca.setMinimumSize(new Dimension(0, 48));
        marca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JLabel logo = new JLabel();
        URL recurso = PrincipalFrame.class.getResource("/imagenes/logo-ven911.png");
        if (recurso != null) {
            Image imagen = new ImageIcon(recurso).getImage().getScaledInstance(30, 38, Image.SCALE_SMOOTH);
            logo.setIcon(new ImageIcon(imagen));
        } else {
            logo.setIcon(new Icono(Icono.Tipo.ESCUDO, 30, Color.WHITE));
        }
        logo.setPreferredSize(new Dimension(34, 44));
        logo.setMaximumSize(new Dimension(34, 44));
        marca.add(logo);
        marca.add(Box.createHorizontalStrut(8));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setAlignmentX(LEFT_ALIGNMENT);
        JLabel nombre = new JLabel("Sistema de");
        nombre.setFont(Tema.fuente(Font.BOLD, 12));
        nombre.setForeground(Color.WHITE);
        JLabel lema = new JLabel("Respuesta Inmediata");
        lema.setFont(Tema.fuente(Font.PLAIN, 11));
        lema.setForeground(new Color(186, 216, 233));
        textos.add(nombre);
        textos.add(lema);
        marca.add(textos);
        return marca;
    }

    private JPanel usuario() {
        JPanel usuario = new JPanel();
        usuario.setOpaque(false);
        usuario.setLayout(new BoxLayout(usuario, BoxLayout.X_AXIS));
        usuario.setAlignmentX(LEFT_ALIGNMENT);
        usuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        Avatar avatar = new Avatar(SesionActual.actual().usuario().iniciales());
        usuario.add(avatar);
        usuario.add(Box.createHorizontalStrut(10));
        JPanel datos = new JPanel();
        datos.setOpaque(false);
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        JLabel nombreUsuario = new JLabel(SesionActual.actual().usuario().nombreCompleto());
        nombreUsuario.setFont(Tema.fuente(Font.BOLD, 11));
        nombreUsuario.setForeground(Color.WHITE);
        JLabel rol = new JLabel(SesionActual.actual().rol().etiqueta());
        rol.setFont(Tema.fuente(Font.PLAIN, 10));
        rol.setForeground(new Color(186, 216, 233));
        datos.add(nombreUsuario);
        datos.add(rol);
        usuario.add(datos);
        usuario.add(Box.createHorizontalGlue());
        JButton salir = Botones.crear("", Icono.Tipo.SALIR, new Color(0, 0, 0, 0), new Color(226, 240, 248),
                null, this::cerrarSesion);
        salir.setToolTipText("Cerrar sesion");
        salir.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        usuario.add(salir);
        return usuario;
    }

    private JButton nav(String clave, String texto, Icono.Tipo icono, Permiso permiso) {
        BotonNav boton = new BotonNav(clave, texto, icono);
        if (permiso != null) {
            boton.setVisible(SesionActual.actual().puede(permiso));
        }
        boton.setAlignmentX(LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        boton.addActionListener(e -> mostrar(clave));
        botonesNav.add(boton);
        return boton;
    }

    private JLabel seccion(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Tema.fuente(Font.BOLD, 9));
        label.setForeground(new Color(148, 184, 207));
        label.setBorder(BorderFactory.createEmptyBorder(2, 10, 6, 0));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JComponent crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(12, 0));
        cabecera.setBackground(Tema.SUPERFICIE);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(12, 20, 12, 22)));

        JPanel izquierda = new JPanel();
        izquierda.setOpaque(false);
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.X_AXIS));
        izquierda.add(atras);
        izquierda.add(Box.createHorizontalStrut(12));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        titulo.setFont(Tema.fuente(Font.BOLD, 19));
        titulo.setForeground(Tema.TEXTO);
        subtitulo.setFont(Tema.fuente(Font.PLAIN, 11));
        subtitulo.setForeground(Tema.SUAVE);
        textos.add(titulo);
        textos.add(subtitulo);
        izquierda.add(textos);
        cabecera.add(izquierda, BorderLayout.WEST);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.X_AXIS));
        Rol rol = SesionActual.actual().rol();
        derecha.add(Etiqueta.de(rol.etiqueta(), Tema.CIAN_FONDO, Tema.CIAN));
        derecha.add(Box.createHorizontalStrut(10));
        derecha.add(Botones.fantasma("Actualizar", Icono.Tipo.ACTUALIZAR, this::recargar));
        derecha.add(Box.createHorizontalStrut(4));
        derecha.add(Botones.fantasma("Contrasena", Icono.Tipo.CANDADO,
                () -> DialogoPassword.abrir(this, contexto)));
        cabecera.add(derecha, BorderLayout.EAST);
        return cabecera;
    }

    @Override
    public void mostrar(String clave) {
        ir(clave, true);
    }

    private void ir(String clave, boolean registrar) {
        if (clave.equals(actual) && paginas.containsKey(clave)) {
            recargar();
            return;
        }
        Modulo modulo = moduloDe(clave);
        if (modulo != null && modulo != moduloActual) {
            moduloActual = modulo;
            actualizarLateral();
        }
        boolean inicio = "inicio".equals(clave);
        contenido.setBorder(inicio ? BorderFactory.createEmptyBorder()
                : BorderFactory.createEmptyBorder(18, 24, 22, 24));
        cabecera.setVisible(!inicio);
        JComponent pagina;
        try {
            pagina = paginas.computeIfAbsent(clave, this::crearPagina);
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
            return;
        }
        contenido.add(pagina, clave);
        tarjetas.show(contenido, clave);
        if (registrar && !clave.equals(actual)) {
            historial.push(actual);
        }
        actual = clave;
        actualizarEncabezado();
        actualizarSeleccion();
        if (pagina instanceof Recargable recargable) {
            try {
                recargable.recargar();
            } catch (RuntimeException e) {
                Errores.mostrar(this, e);
            }
        }
    }

    @Override
    public void volver() {
        if (historial.isEmpty()) {
            ir("inicio", false);
            return;
        }
        String anterior = historial.pop();
        ir(anterior, false);
    }

    @Override
    public void recargar() {
        JComponent pagina = paginas.get(actual);
        if (pagina instanceof Recargable recargable) {
            try {
                recargable.recargar();
            } catch (RuntimeException e) {
                Errores.mostrar(this, e);
            }
        }
    }

    @Override
    public void abrirFicha(int bienId) {
        mostrar("ficha:" + bienId);
    }

    @Override
    public ContextoApp contexto() {
        return contexto;
    }

    public void cerrarSesion() {
        if (!Errores.confirmar(this, "¿Desea cerrar la sesion actual?", "Cerrar sesion")) {
            return;
        }
        contexto.autenticacion().cerrarSesion();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame(contexto).setVisible(true));
    }

    private JComponent crearPagina(String clave) {
        if (clave.startsWith("ficha:")) {
            return new PanelFichaBien(this, contexto, Integer.parseInt(clave.substring(6)));
        }
        if (clave.startsWith("bien-editar:")) {
            return new PanelBienForm(this, contexto, Integer.parseInt(clave.substring(12)));
        }
        return switch (clave) {
            case "inicio" -> new PanelInicio(this, this::cerrarSesion);
            case "inventario" -> new PanelInventario(this, contexto);
            case "bien-nuevo" -> new PanelBienForm(this, contexto, null);
            case "catalogo" -> new PanelCatalogos(this, contexto);
            case "ubicaciones" -> new PanelUbicaciones(this, contexto);
            case "personas" -> new PanelPersonas(this, contexto);
            case "asignaciones" -> new PanelAsignaciones(this, contexto);
            case "movimientos" -> new PanelMovimientos(this, contexto);
            case "mantenimiento" -> new PanelMantenimiento(this, contexto);
            case "inspecciones" -> new PanelInspecciones(this, contexto);
            case "prestamos" -> new PanelPrestamos(this, contexto);
            case "documentos" -> new PanelDocumentos(this, contexto);
            case "expedientes" -> new PanelExpedientes(this, contexto);
            case "desincorporaciones" -> new PanelDesincorporaciones(this, contexto);
            case "reportes", "reportes-inventario" -> new PanelReportes(this, contexto,
                    PanelReportes.Seccion.INVENTARIO);
            case "reportes-operaciones" -> new PanelReportes(this, contexto,
                    PanelReportes.Seccion.OPERACIONES);
            case "reportes-control" -> new PanelReportes(this, contexto,
                    PanelReportes.Seccion.CONTROL);
            case "reportes-exportacion" -> new PanelReportes(this, contexto,
                    PanelReportes.Seccion.EXPORTACION);
            case "usuarios" -> new PanelUsuarios(this, contexto);
            case "alertas" -> new PanelAlertas(contexto);
            case "configuracion" -> new PanelConfiguracion(this, contexto);
            case "auditoria" -> new PanelAuditoria(this, contexto);
            default -> throw new IllegalArgumentException("Pagina desconocida: " + clave);
        };
    }

    private void actualizarEncabezado() {
        String[] textos = tituloDe(actual);
        titulo.setText(textos[0]);
        subtitulo.setText(textos[1]);
        atras.setEnabled(!historial.isEmpty());
        atras.setVisible(!historial.isEmpty());
    }

    private void actualizarSeleccion() {
        for (BotonNav boton : botonesNav) {
            boton.seleccionado(actual.equals(boton.clave) || (boton.clave.equals("inventario")
                    && (actual.startsWith("ficha:") || actual.startsWith("bien-editar:"))));
        }
    }

    private static String[] tituloDe(String clave) {
        if (clave.startsWith("ficha:")) {
            return new String[]{"Ficha del bien", "Informacion patrimonial, historial y documentos"};
        }
        if (clave.startsWith("bien-editar:")) {
            return new String[]{"Editar bien", "Actualice los datos del registro patrimonial"};
        }
        return switch (clave) {
            case "inicio" -> new String[]{"Inicio", "Acceso a los modulos del sistema"};
            case "inventario" -> new String[]{"Inventario de bienes", "Busque, filtre y abra la ficha de cada bien"};
            case "bien-nuevo" -> new String[]{"Registrar bien", "Incorpore un bien inventariable al patrimonio"};
            case "catalogo" -> new String[]{"Catalogo y clasificacion", "Categorias, subcategorias y bienes asociados"};
            case "ubicaciones" -> new String[]{"Sedes y ubicaciones", "Estructura fisica y organizativa"};
            case "personas" -> new String[]{"Personas y responsables", "Responsables de uso, administrativos y patrimoniales"};
            case "asignaciones" -> new String[]{"Asignaciones", "Entregas, actas y responsables vigentes"};
            case "movimientos" -> new String[]{"Movimientos y traslados", "Trazabilidad de la ubicacion de los bienes"};
            case "mantenimiento" -> new String[]{"Mantenimiento", "Preventivo y correctivo"};
            case "inspecciones" -> new String[]{"Inspecciones", "Fiscalizacion y condicion fisica"};
            case "prestamos" -> new String[]{"Prestamos y comodatos", "Salidas temporales y devoluciones"};
            case "expedientes" -> new String[]{"Expedientes", "Documentos y actuaciones administrativas"};
            case "desincorporaciones" -> new String[]{"Desincorporaciones", "Procesos con soporte y autorizacion"};
            case "documentos" -> new String[]{"Documentos", "Soportes digitales de bienes y expedientes"};
            case "reportes", "reportes-inventario" ->
                    new String[]{"Reportes de inventario", "Inventarios generales y trimestrales"};
            case "reportes-operaciones" ->
                    new String[]{"Reportes de operaciones", "Movimientos y asignaciones"};
            case "reportes-control" ->
                    new String[]{"Reportes de control", "Mantenimiento e inspecciones"};
            case "reportes-exportacion" ->
                    new String[]{"Exportacion e impresion", "Archivos PDF y hojas de calculo generados"};
            case "usuarios" -> new String[]{"Administracion de usuarios", "Cuentas y roles del sistema"};
            case "alertas" -> new String[]{"Alertas y pendientes", "Inspecciones, mantenimientos, prestamos y desincorporaciones"};
            case "configuracion" -> new String[]{"Configuracion y respaldos", "Parametros institucionales y copias de seguridad"};
            case "auditoria" -> new String[]{"Auditoria", "Registro de operaciones del sistema"};
            default -> new String[]{"SIGEP-911", " "};
        };
    }

    private static Modulo moduloDe(String clave) {
        if ("inicio".equals(clave)) {
            return Modulo.INICIO;
        }
        if (clave.startsWith("ficha:") || clave.startsWith("bien-editar:")) {
            return Modulo.BIENES;
        }
        return switch (clave) {
            case "inventario", "bien-nuevo", "catalogo" -> Modulo.BIENES;
            case "asignaciones", "movimientos", "prestamos", "desincorporaciones" -> Modulo.GESTION;
            case "mantenimiento", "inspecciones" -> Modulo.CONTROL;
            case "documentos", "expedientes" -> Modulo.DOCUMENTACION;
            case "reportes", "reportes-inventario", "reportes-operaciones", "reportes-control",
                 "reportes-exportacion" -> Modulo.REPORTES;
            case "usuarios", "personas", "ubicaciones", "alertas", "configuracion", "auditoria" ->
                    Modulo.ADMINISTRACION;
            default -> null;
        };
    }

    private static List<Opcion> opciones(Modulo modulo) {
        return switch (modulo) {
            case BIENES -> List.of(
                    new Opcion("inventario", "Inventario", Icono.Tipo.CAJA, Permiso.BIENES_VER),
                    new Opcion("bien-nuevo", "Registrar bien", Icono.Tipo.MAS, Permiso.BIENES_CREAR),
                    new Opcion("catalogo", "Catalogo", Icono.Tipo.LISTA, Permiso.CATALOGO_VER));
            case GESTION -> List.of(
                    new Opcion("asignaciones", "Asignaciones y entregas", Icono.Tipo.DOCUMENTO,
                            Permiso.ASIGNACIONES_VER),
                    new Opcion("movimientos", "Movimientos y traslados", Icono.Tipo.FLECHA,
                            Permiso.MOVIMIENTOS_VER),
                    new Opcion("prestamos", "Prestamos y comodatos", Icono.Tipo.RELOJ,
                            Permiso.PRESTAMOS_VER),
                    new Opcion("desincorporaciones", "Desincorporaciones", Icono.Tipo.ELIMINAR,
                            Permiso.DESINCORPORACIONES_VER));
            case CONTROL -> List.of(
                    new Opcion("mantenimiento", "Mantenimiento", Icono.Tipo.HERRAMIENTA,
                            Permiso.MANTENIMIENTO_VER),
                    new Opcion("inspecciones", "Inspecciones", Icono.Tipo.ESCUDO,
                            Permiso.INSPECCIONES_VER));
            case DOCUMENTACION -> List.of(
                    new Opcion("documentos", "Documentos", Icono.Tipo.DOCUMENTO,
                            Permiso.DOCUMENTOS_GESTIONAR),
                    new Opcion("expedientes", "Expedientes", Icono.Tipo.DOCUMENTO,
                            Permiso.EXPEDIENTES_VER));
            case REPORTES -> List.of(
                    new Opcion("reportes-inventario", "Reportes de inventario", Icono.Tipo.GRAFICO,
                            Permiso.REPORTES_VER),
                    new Opcion("reportes-operaciones", "Reportes de operaciones", Icono.Tipo.FLECHA,
                            Permiso.REPORTES_VER),
                    new Opcion("reportes-control", "Reportes de control", Icono.Tipo.ESCUDO,
                            Permiso.REPORTES_VER),
                    new Opcion("reportes-exportacion", "Exportacion e impresion", Icono.Tipo.DOCUMENTO,
                            Permiso.REPORTES_VER));
            case ADMINISTRACION -> List.of(
                    new Opcion("usuarios", "Usuarios y roles", Icono.Tipo.PERSONA,
                            Permiso.USUARIOS_ADMINISTRAR),
                    new Opcion("personas", "Personas y responsables", Icono.Tipo.PERSONA,
                            Permiso.PERSONAS_VER),
                    new Opcion("ubicaciones", "Sedes y ubicaciones", Icono.Tipo.UBICACION,
                            Permiso.UBICACIONES_VER),
                    new Opcion("alertas", "Alertas y pendientes", Icono.Tipo.ALERTA,
                            Permiso.DASHBOARD_VER),
                    new Opcion("configuracion", "Configuracion y respaldos", Icono.Tipo.LLAVE,
                            Permiso.CONFIGURACION_VER),
                    new Opcion("auditoria", "Auditoria", Icono.Tipo.ESCUDO,
                            Permiso.AUDITORIA_VER));
            case INICIO -> List.of();
        };
    }

    private enum Modulo {
        INICIO("Inicio"),
        BIENES("Bienes"),
        GESTION("Asignaciones y movimientos"),
        CONTROL("Mantenimiento e inspecciones"),
        DOCUMENTACION("Documentacion"),
        REPORTES("Reportes"),
        ADMINISTRACION("Administracion");

        private final String etiqueta;

        Modulo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        private String etiqueta() {
            return etiqueta;
        }
    }

    private record Opcion(String clave, String texto, Icono.Tipo icono, Permiso permiso) {
    }

    private static final class BotonNav extends JButton {
        private final String clave;
        private boolean seleccionado;

        private BotonNav(String clave, String texto, Icono.Tipo icono) {
            super(texto);
            this.clave = clave;
            setIcon(new Icono(icono, 17, new Color(203, 224, 236)));
            setFont(Tema.fuente(Font.PLAIN, 12));
            setForeground(new Color(226, 240, 248));
            setHorizontalAlignment(LEFT);
            setIconTextGap(11);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setOpaque(false);
        }

        private void seleccionado(boolean valor) {
            if (seleccionado != valor) {
                seleccionado = valor;
                setForeground(valor ? Color.WHITE : new Color(226, 240, 248));
                setFont(Tema.fuente(valor ? Font.BOLD : Font.PLAIN, 12));
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (seleccionado || getModel().isRollover()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, seleccionado ? 34 : 18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (seleccionado) {
                    g2.setColor(new Color(94, 234, 212));
                    g2.fillRoundRect(0, 7, 3, getHeight() - 14, 3, 3);
                }
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    private static final class Avatar extends JComponent {
        private final String iniciales;

        private Avatar(String iniciales) {
            this.iniciales = iniciales;
            setPreferredSize(new Dimension(36, 36));
            setMaximumSize(new Dimension(36, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(42, 157, 143));
            g2.fillOval(0, 0, 36, 36);
            g2.setColor(Color.WHITE);
            g2.setFont(Tema.fuente(Font.BOLD, 12));
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int x = (36 - fm.stringWidth(iniciales)) / 2;
            int y = (36 - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(iniciales, x, y);
            g2.dispose();
        }
    }

    private static final class PanelLateral extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new java.awt.GradientPaint(0, 0, Tema.AZUL_OSCURO, 0, getHeight(), Tema.AZUL));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    public static void abrir(ContextoApp contexto) {
        new PrincipalFrame(contexto).setVisible(true);
    }
}
