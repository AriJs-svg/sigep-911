package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Asignacion;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.CondicionFisica;
import com.ven911.sigep.domain.Desincorporacion;
import com.ven911.sigep.domain.Documento;
import com.ven911.sigep.domain.EstadoAsignacion;
import com.ven911.sigep.domain.EstadoDesincorporacion;
import com.ven911.sigep.domain.EstadoMantenimiento;
import com.ven911.sigep.domain.EstadoPrestamo;
import com.ven911.sigep.domain.Expediente;
import com.ven911.sigep.domain.Inspeccion;
import com.ven911.sigep.domain.Mantenimiento;
import com.ven911.sigep.domain.MotivoDesincorporacion;
import com.ven911.sigep.domain.Movimiento;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.Prestamo;
import com.ven911.sigep.domain.RegistroAuditoria;
import com.ven911.sigep.domain.ResultadoInspeccion;
import com.ven911.sigep.domain.TipoAsignacion;
import com.ven911.sigep.domain.TipoDocumento;
import com.ven911.sigep.domain.TipoMantenimiento;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.domain.TipoPrestamo;
import com.ven911.sigep.domain.Ubicacion;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.Recargable;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Dialogo;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Etiqueta;
import com.ven911.sigep.ui.components.Formulario;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.components.LineaTiempo;
import com.ven911.sigep.ui.components.Scroll;
import com.ven911.sigep.ui.components.Seccion;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.components.VisorFoto;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Dinero;
import com.ven911.sigep.util.Fechas;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Ficha individual del bien con secciones, historial y documentos. */
public final class PanelFichaBien extends JPanel implements Recargable {

    private final Navegador nav;
    private final ContextoApp contexto;
    private final int bienId;
    private Bien bien;

    private final JPanel encabezado = new JPanel(new BorderLayout());
    private final JPanel general = new JPanel(new GridLayout(0, 2, 14, 14));
    private final JPanel asignaciones = lista();
    private final JPanel movimientos = lista();
    private final JPanel mantenimientos = lista();
    private final JPanel inspecciones = lista();
    private final JPanel prestamos = lista();
    private final JPanel documentos = lista();
    private final JPanel expedientes = lista();
    private final JPanel desincorporaciones = lista();
    private final JPanel historial = lista();

    public PanelFichaBien(Navegador nav, ContextoApp contexto, int bienId) {
        super(new BorderLayout(0, 12));
        this.nav = nav;
        this.contexto = contexto;
        this.bienId = bienId;
        setOpaque(false);

        encabezado.setOpaque(false);
        add(encabezado, BorderLayout.NORTH);

        general.setOpaque(false);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Tema.fuente(Font.BOLD, 11));
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.addTab("General", Scroll.vertical(general));
        tabs.addTab("Asignaciones", Scroll.vertical(asignaciones));
        tabs.addTab("Movimientos", Scroll.vertical(movimientos));
        tabs.addTab("Mantenimiento", Scroll.vertical(mantenimientos));
        tabs.addTab("Inspecciones", Scroll.vertical(inspecciones));
        tabs.addTab("Prestamos", Scroll.vertical(prestamos));
        tabs.addTab("Documentos", Scroll.vertical(documentos));
        tabs.addTab("Expedientes", Scroll.vertical(expedientes));
        tabs.addTab("Desincorporacion", Scroll.vertical(desincorporaciones));
        tabs.addTab("Historial", Scroll.vertical(historial));
        add(tabs, BorderLayout.CENTER);
        recargar();
    }

    private static JPanel lista() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 2, 16, 2));
        return panel;
    }

    @Override
    public void recargar() {
        bien = contexto.bienes().buscar(bienId);
        encabezado.removeAll();
        encabezado.add(crearEncabezado(), BorderLayout.CENTER);
        encabezado.revalidate();
        encabezado.repaint();
        llenarGeneral();
        llenarAsignaciones();
        llenarMovimientos();
        llenarMantenimientos();
        llenarInspecciones();
        llenarPrestamos();
        llenarDocumentos();
        llenarExpedientes();
        llenarDesincorporaciones();
        llenarHistorial();
    }

    private JComponent crearEncabezado() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(18, 0));
        VisorFoto foto = new VisorFoto();
        foto.setPreferredSize(new Dimension(220, 165));
        foto.cargar(contexto.documentos().fotoPrincipal(bien));
        tarjeta.add(foto, BorderLayout.WEST);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JPanel linea = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linea.setOpaque(false);
        linea.setAlignmentX(LEFT_ALIGNMENT);
        JLabel codigo = new JLabel(bien.codigoPatrimonial());
        codigo.setFont(Tema.fuente(Font.BOLD, 12));
        codigo.setForeground(Tema.CIAN);
        linea.add(codigo);
        linea.add(Etiqueta.estado(bien.estado()));
        linea.add(Etiqueta.suave(bien.categoriaNombre()));
        centro.add(linea);
        JLabel nombre = new JLabel(bien.nombre());
        nombre.setFont(Tema.fuente(Font.BOLD, 22));
        nombre.setForeground(Tema.TEXTO);
        nombre.setAlignmentX(LEFT_ALIGNMENT);
        centro.add(nombre);
        JLabel descripcion = new JLabel(bien.descripcion() == null || bien.descripcion().isBlank()
                ? "Sin descripcion" : bien.descripcion());
        descripcion.setFont(Tema.fuente(Font.PLAIN, 11));
        descripcion.setForeground(Tema.SUAVE);
        descripcion.setAlignmentX(LEFT_ALIGNMENT);
        centro.add(descripcion);
        centro.add(Box.createVerticalStrut(10));
        JPanel datos = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        datos.setOpaque(false);
        datos.setAlignmentX(LEFT_ALIGNMENT);
        datos.add(Paginas.dato("Ubicacion", bien.ubicacionDescrita()));
        datos.add(Paginas.dato("Responsable de uso", bien.responsableUsoNombre()));
        datos.add(Paginas.dato("Valor", Dinero.formatear(bien.valorAdquisicion(), bien.moneda())));
        datos.add(Paginas.dato("Ingreso", Fechas.visual(bien.fechaIngreso())));
        centro.add(datos);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new GridLayout(0, 1, 4, 4));
        acciones.setOpaque(false);
        if (SesionActual.actual().puede(Permiso.BIENES_EDITAR)) {
            acciones.add(Botones.secundario("Editar", Icono.Tipo.EDITAR,
                    () -> nav.mostrar("bien-editar:" + bienId)));
        }
        if (SesionActual.actual().puede(Permiso.ASIGNACIONES_CREAR)) {
            acciones.add(Botones.secundario("Asignar", Icono.Tipo.PERSONA, this::asignar));
        }
        if (SesionActual.actual().puede(Permiso.MOVIMIENTOS_REGISTRAR)) {
            acciones.add(Botones.secundario("Trasladar", Icono.Tipo.FLECHA, this::trasladar));
        }
        if (SesionActual.actual().puede(Permiso.MANTENIMIENTO_GESTIONAR)) {
            acciones.add(Botones.secundario("Mantenimiento", Icono.Tipo.HERRAMIENTA, this::programarMantenimiento));
        }
        if (SesionActual.actual().puede(Permiso.INSPECCIONES_GESTIONAR)) {
            acciones.add(Botones.secundario("Inspeccionar", Icono.Tipo.ESCUDO, this::inspeccionar));
        }
        if (SesionActual.actual().puede(Permiso.PRESTAMOS_CREAR)) {
            acciones.add(Botones.secundario("Prestar", Icono.Tipo.RELOJ, this::prestar));
        }
        if (SesionActual.actual().puede(Permiso.DOCUMENTOS_GESTIONAR)) {
            acciones.add(Botones.secundario("Adjuntar", Icono.Tipo.DOCUMENTO,
                    () -> adjuntar(null)));
            acciones.add(Botones.secundario("Foto", Icono.Tipo.FOTO, this::cambiarFoto));
        }
        if (SesionActual.actual().puede(Permiso.DESINCORPORACIONES_SOLICITAR)) {
            acciones.add(Botones.peligro("Desincorporar", Icono.Tipo.ELIMINAR, this::solicitarDesincorporacion));
        }
        tarjeta.add(acciones, BorderLayout.EAST);
        return tarjeta;
    }

    private void llenarGeneral() {
        general.removeAll();
        general.add(Seccion.simple("Identificacion",
                Paginas.dato("Codigo patrimonial", bien.codigoPatrimonial()),
                Paginas.dato("Codigo anterior", bien.codigoAnterior()),
                Paginas.dato("Nombre", bien.nombre()),
                Paginas.dato("Descripcion", bien.descripcion()),
                Paginas.dato("Marca", bien.marca()),
                Paginas.dato("Modelo", bien.modelo()),
                Paginas.dato("Serial", bien.serial()),
                Paginas.dato("Color", bien.color()),
                Paginas.dato("Material", bien.material()),
                Paginas.dato("Dimensiones", bien.dimensiones())));
        general.add(Seccion.simple("Clasificacion",
                Paginas.dato("Categoria", bien.categoriaNombre()),
                Paginas.dato("Estado", bien.estado().etiqueta()),
                Paginas.dato("Condicion fisica", bien.condicionFisica().etiqueta())));
        general.add(Seccion.simple("Adquisicion y titularidad",
                Paginas.dato("Fecha de ingreso", Fechas.visual(bien.fechaIngreso())),
                Paginas.dato("Valor", Dinero.formatear(bien.valorAdquisicion(), bien.moneda())),
                Paginas.dato("Forma de adquisicion", bien.formaAdquisicion().etiqueta()),
                Paginas.dato("Documento", bien.numeroDocumentoAdquisicion()),
                Paginas.dato("Proveedor", bien.proveedor()),
                Paginas.dato("Titularidad", bien.titularidad().etiqueta())));
        general.add(Seccion.simple("Ubicacion",
                Paginas.dato("Ubicacion actual", bien.ubicacionDescrita()),
                Paginas.dato("Departamento", bien.departamentoNombre()),
                Paginas.dato("Sede", bien.sedeNombre())));
        general.add(Seccion.simple("Responsables",
                Paginas.dato("Responsable de uso", bien.responsableUsoNombre()),
                Paginas.dato("Responsable administrativo", bien.responsableAdminNombre()),
                Paginas.dato("Responsable patrimonial", bien.responsablePatrimonialNombre())));
        general.add(Seccion.simple("Registro y observaciones",
                Paginas.dato("Creado por", bien.creadoPor()),
                Paginas.dato("Creado en", Fechas.visual(bien.creadoEn())),
                Paginas.dato("Actualizado por", bien.actualizadoPor()),
                Paginas.dato("Observaciones", bien.observaciones())));
        general.revalidate();
        general.repaint();
    }

    private void llenarAsignaciones() {
        asignaciones.removeAll();
        if (SesionActual.actual().puede(Permiso.ASIGNACIONES_CREAR)) {
            asignaciones.add(barraAccion("Nueva asignacion", Icono.Tipo.MAS, this::asignar));
        }
        List<Asignacion> lista = contexto.asignaciones().porBien(bienId);
        if (lista.isEmpty()) {
            asignaciones.add(Paginas.sinDatos("El bien no tiene asignaciones registradas"));
        }
        for (Asignacion asignacion : lista) {
            Tarjeta fila = new Tarjeta(new BorderLayout(10, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            centro.add(Paginas.titulo(asignacion.personaNombre() + " · " + asignacion.tipo().etiqueta(), 12));
            centro.add(Paginas.etiqueta("Entrega " + Fechas.visual(asignacion.fechaEntrega())
                    + (asignacion.fechaDevolucion() == null ? "" : " · Devolucion "
                    + Fechas.visual(asignacion.fechaDevolucion()))
                    + " · Acta " + (asignacion.actaNumero() == null ? "—" : asignacion.actaNumero())));
            fila.add(centro, BorderLayout.CENTER);
            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            derecha.setOpaque(false);
            derecha.add(Paginas.estado(asignacion.estado().name(), asignacion.estado().etiqueta()));
            if (asignacion.estado() == EstadoAsignacion.PENDIENTE
                    && SesionActual.actual().puede(Permiso.ASIGNACIONES_APROBAR)) {
                derecha.add(Botones.pequeno("Aprobar", Icono.Tipo.CHECK, () -> {
                    String acta = JOptionPane.showInputDialog(this, "Numero de acta:", asignacion.actaNumero());
                    if (acta != null) {
                        ejecutar(() -> contexto.asignaciones().aprobar(asignacion.id(), acta));
                    }
                }));
            }
            if (asignacion.estado() == EstadoAsignacion.VIGENTE
                    && SesionActual.actual().puede(Permiso.ASIGNACIONES_CERRAR)) {
                derecha.add(Botones.pequeno("Devolver", Icono.Tipo.FLECHA, () -> devolverAsignacion(asignacion)));
            }
            fila.add(derecha, BorderLayout.EAST);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
            asignaciones.add(fila);
            asignaciones.add(Box.createVerticalStrut(8));
        }
        refrescar(asignaciones);
    }

    private void llenarMovimientos() {
        movimientos.removeAll();
        if (SesionActual.actual().puede(Permiso.MOVIMIENTOS_REGISTRAR)) {
            movimientos.add(barraAccion("Registrar movimiento", Icono.Tipo.MAS, this::trasladar));
        }
        LineaTiempo linea = new LineaTiempo();
        List<Movimiento> lista = contexto.movimientos().porBien(bienId);
        if (lista.isEmpty()) {
            linea.agregar("—", "Sin movimientos", "El bien no registra movimientos", Tema.SUAVE);
        }
        for (Movimiento movimiento : lista) {
            linea.agregar(Fechas.visual(movimiento.fecha()), movimiento.tipo().etiqueta(),
                    movimiento.motivo() + " · " + movimiento.usuario(), Tema.CIAN);
        }
        linea.setAlignmentX(LEFT_ALIGNMENT);
        movimientos.add(linea);
        refrescar(movimientos);
    }

    private void llenarMantenimientos() {
        mantenimientos.removeAll();
        if (SesionActual.actual().puede(Permiso.MANTENIMIENTO_GESTIONAR)) {
            mantenimientos.add(barraAccion("Programar mantenimiento", Icono.Tipo.MAS, this::programarMantenimiento));
        }
        List<Mantenimiento> lista = contexto.mantenimiento().porBien(bienId);
        if (lista.isEmpty()) {
            mantenimientos.add(Paginas.sinDatos("Sin mantenimientos registrados"));
        }
        for (Mantenimiento mantenimiento : lista) {
            Tarjeta fila = new Tarjeta(new BorderLayout(10, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            centro.add(Paginas.titulo(mantenimiento.tipo().etiqueta() + " · "
                    + mantenimiento.descripcion(), 12));
            centro.add(Paginas.etiqueta("Programado " + Fechas.visual(mantenimiento.fechaProgramada())
                    + " · Costo " + Dinero.formatear(mantenimiento.costo())));
            fila.add(centro, BorderLayout.CENTER);
            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            derecha.setOpaque(false);
            derecha.add(Paginas.estado(mantenimiento.estado().name(), mantenimiento.estado().etiqueta()));
            if (SesionActual.actual().puede(Permiso.MANTENIMIENTO_GESTIONAR)
                    && (mantenimiento.estado() == EstadoMantenimiento.PROGRAMADO
                    || mantenimiento.estado() == EstadoMantenimiento.EN_PROCESO)) {
                if (mantenimiento.estado() == EstadoMantenimiento.PROGRAMADO) {
                    derecha.add(Botones.pequeno("Iniciar", Icono.Tipo.FLECHA,
                            () -> ejecutar(() -> contexto.mantenimiento().iniciar(mantenimiento.id()))));
                }
                derecha.add(Botones.pequeno("Finalizar", Icono.Tipo.CHECK,
                        () -> finalizarMantenimiento(mantenimiento)));
            }
            fila.add(derecha, BorderLayout.EAST);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
            mantenimientos.add(fila);
            mantenimientos.add(Box.createVerticalStrut(8));
        }
        refrescar(mantenimientos);
    }

    private void llenarInspecciones() {
        inspecciones.removeAll();
        if (SesionActual.actual().puede(Permiso.INSPECCIONES_GESTIONAR)) {
            inspecciones.add(barraAccion("Registrar inspeccion", Icono.Tipo.MAS, this::inspeccionar));
        }
        List<Inspeccion> lista = contexto.inspecciones().porBien(bienId);
        if (lista.isEmpty()) {
            inspecciones.add(Paginas.sinDatos("Sin inspecciones registradas"));
        }
        for (Inspeccion inspeccion : lista) {
            Tarjeta fila = new Tarjeta(new BorderLayout(10, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            centro.add(Paginas.titulo("Inspeccion del " + Fechas.visual(inspeccion.fecha()), 12));
            centro.add(Paginas.etiqueta("Inspector: " + inspeccion.inspector() + " · Condicion "
                    + inspeccion.condicionEncontrada().etiqueta()));
            fila.add(centro, BorderLayout.CENTER);
            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            derecha.setOpaque(false);
            derecha.add(Paginas.estado(inspeccion.resultado().name(), inspeccion.resultado().etiqueta()));
            fila.add(derecha, BorderLayout.EAST);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            inspecciones.add(fila);
            inspecciones.add(Box.createVerticalStrut(8));
        }
        refrescar(inspecciones);
    }

    private void llenarPrestamos() {
        prestamos.removeAll();
        if (SesionActual.actual().puede(Permiso.PRESTAMOS_CREAR)) {
            prestamos.add(barraAccion("Nuevo prestamo o comodato", Icono.Tipo.MAS, this::prestar));
        }
        List<Prestamo> lista = contexto.prestamos().porBien(bienId);
        if (lista.isEmpty()) {
            prestamos.add(Paginas.sinDatos("Sin prestamos registrados"));
        }
        for (Prestamo prestamo : lista) {
            Tarjeta fila = new Tarjeta(new BorderLayout(10, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            centro.add(Paginas.titulo(prestamo.tipo().etiqueta() + " a " + prestamo.personaNombre(), 12));
            centro.add(Paginas.etiqueta("Desde " + Fechas.visual(prestamo.fechaInicio())
                    + " hasta " + Fechas.visual(prestamo.fechaFinPrevista())));
            fila.add(centro, BorderLayout.CENTER);
            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            derecha.setOpaque(false);
            derecha.add(Paginas.estado(prestamo.estado().name(), prestamo.estado().etiqueta()));
            if (prestamo.estado() == EstadoPrestamo.SOLICITADO
                    && SesionActual.actual().puede(Permiso.PRESTAMOS_APROBAR)) {
                derecha.add(Botones.pequeno("Aprobar", Icono.Tipo.CHECK,
                        () -> ejecutar(() -> contexto.prestamos().aprobar(prestamo.id()))));
            }
            if (prestamo.estado() == EstadoPrestamo.VIGENTE
                    && SesionActual.actual().puede(Permiso.PRESTAMOS_CERRAR)) {
                derecha.add(Botones.pequeno("Devolver", Icono.Tipo.FLECHA, () -> devolverPrestamo(prestamo)));
            }
            fila.add(derecha, BorderLayout.EAST);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
            prestamos.add(fila);
            prestamos.add(Box.createVerticalStrut(8));
        }
        refrescar(prestamos);
    }

    private void llenarDocumentos() {
        documentos.removeAll();
        if (SesionActual.actual().puede(Permiso.DOCUMENTOS_GESTIONAR)) {
            documentos.add(barraAccion("Adjuntar documento", Icono.Tipo.MAS, () -> adjuntar(null)));
        }
        List<Documento> lista = contexto.documentos().porBien(bienId);
        if (lista.isEmpty()) {
            documentos.add(Paginas.sinDatos("Sin documentos adjuntos"));
        }
        for (Documento documento : lista) {
            Tarjeta fila = new Tarjeta(new BorderLayout(10, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            centro.add(Paginas.titulo(documento.nombre(), 12));
            centro.add(Paginas.etiqueta(documento.tipo().etiqueta() + " · " + tamano(documento.tamanoBytes())
                    + " · " + Fechas.visual(documento.subidoEn())));
            fila.add(centro, BorderLayout.CENTER);
            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            derecha.setOpaque(false);
            derecha.add(Botones.pequeno("Abrir", Icono.Tipo.DOCUMENTO,
                    () -> ejecutar(() -> contexto.documentos().abrir(documento))));
            if (SesionActual.actual().puede(Permiso.DOCUMENTOS_ELIMINAR)) {
                derecha.add(Botones.pequeno("Eliminar", Icono.Tipo.ELIMINAR, () -> eliminarDocumento(documento)));
            }
            fila.add(derecha, BorderLayout.EAST);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
            documentos.add(fila);
            documentos.add(Box.createVerticalStrut(8));
        }
        refrescar(documentos);
    }

    private void llenarExpedientes() {
        expedientes.removeAll();
        if (SesionActual.actual().puede(Permiso.EXPEDIENTES_GESTIONAR)) {
            expedientes.add(barraAccion("Abrir expediente del bien", Icono.Tipo.MAS, this::abrirExpediente));
        }
        List<Expediente> lista = contexto.expedientes().porBien(bienId);
        if (lista.isEmpty()) {
            expedientes.add(Paginas.sinDatos("El bien no tiene expedientes asociados"));
        }
        for (Expediente expediente : lista) {
            Tarjeta fila = new Tarjeta(new BorderLayout(10, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            centro.add(Paginas.titulo(expediente.codigo() + " · " + expediente.asunto(), 12));
            centro.add(Paginas.etiqueta(expediente.tipo().etiqueta() + " · Apertura "
                    + Fechas.visual(expediente.fechaApertura())));
            fila.add(centro, BorderLayout.CENTER);
            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            derecha.setOpaque(false);
            derecha.add(Paginas.estado(expediente.estado().name(), expediente.estado().etiqueta()));
            fila.add(derecha, BorderLayout.EAST);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
            expedientes.add(fila);
            expedientes.add(Box.createVerticalStrut(8));
        }
        refrescar(expedientes);
    }

    private void llenarDesincorporaciones() {
        desincorporaciones.removeAll();
        if (SesionActual.actual().puede(Permiso.DESINCORPORACIONES_SOLICITAR)) {
            desincorporaciones.add(barraAccion("Solicitar desincorporacion", Icono.Tipo.MAS,
                    this::solicitarDesincorporacion));
        }
        List<Desincorporacion> lista = contexto.desincorporaciones().porBien(bienId);
        if (lista.isEmpty()) {
            desincorporaciones.add(Paginas.sinDatos("El bien no tiene procesos de desincorporacion"));
        }
        for (Desincorporacion desincorporacion : lista) {
            Tarjeta fila = new Tarjeta(new BorderLayout(10, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            centro.add(Paginas.titulo("Motivo: " + desincorporacion.motivo().etiqueta(), 12));
            centro.add(Paginas.etiqueta("Solicitado " + Fechas.visual(desincorporacion.fechaSolicitud())
                    + (desincorporacion.dictamen() == null ? "" : " · " + desincorporacion.dictamen())));
            fila.add(centro, BorderLayout.CENTER);
            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            derecha.setOpaque(false);
            derecha.add(Paginas.estado(desincorporacion.estado().name(), desincorporacion.estado().etiqueta()));
            if (SesionActual.actual().puede(Permiso.DESINCORPORACIONES_APROBAR)) {
                if (desincorporacion.estado() == EstadoDesincorporacion.SOLICITADA
                        || desincorporacion.estado() == EstadoDesincorporacion.EN_REVISION) {
                    derecha.add(Botones.pequeno("Aprobar", Icono.Tipo.CHECK, () -> dictaminar(desincorporacion,
                            false)));
                    derecha.add(Botones.pequeno("Rechazar", Icono.Tipo.ELIMINAR, () -> dictaminar(desincorporacion,
                            true)));
                }
                if (desincorporacion.estado() == EstadoDesincorporacion.APROBADA
                        && SesionActual.actual().puede(Permiso.BIENES_DESINCORPORAR)) {
                    derecha.add(Botones.pequeno("Ejecutar", Icono.Tipo.FLECHA,
                            () -> ejecutarDesincorporacion(desincorporacion)));
                }
            }
            fila.add(derecha, BorderLayout.EAST);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
            desincorporaciones.add(fila);
            desincorporaciones.add(Box.createVerticalStrut(8));
        }
        refrescar(desincorporaciones);
    }

    private void llenarHistorial() {
        historial.removeAll();
        historial.add(Paginas.titulo("Historial de codigos", 13));
        historial.add(Box.createVerticalStrut(6));
        List<com.ven911.sigep.repository.BienRepositorio.CambioCodigo> cambios =
                contexto.bienes().historialCodigos(bienId);
        if (cambios.isEmpty()) {
            historial.add(Paginas.etiqueta("Sin cambios de codigo registrados"));
        }
        for (com.ven911.sigep.repository.BienRepositorio.CambioCodigo cambio : cambios) {
            historial.add(Paginas.etiqueta(Fechas.visual(cambio.fecha()) + " · " + cambio.codigo()
                    + " · " + cambio.motivo() + " · " + cambio.usuario()));
            historial.add(Box.createVerticalStrut(4));
        }
        historial.add(Box.createVerticalStrut(14));
        historial.add(Paginas.titulo("Trazabilidad de operaciones", 13));
        historial.add(Box.createVerticalStrut(6));
        if (SesionActual.actual().puede(Permiso.AUDITORIA_VER)) {
            List<RegistroAuditoria> registros = contexto.auditoria().consultar(bien.codigoPatrimonial(), "bien",
                    null, 100);
            if (registros.isEmpty()) {
                historial.add(Paginas.etiqueta("Sin operaciones registradas en auditoria"));
            }
            for (RegistroAuditoria registro : registros) {
                historial.add(Paginas.etiqueta(Fechas.visual(registro.fecha()) + " · " + registro.accion()
                        + " · " + registro.usuario() + " · " + registro.detalle()));
                historial.add(Box.createVerticalStrut(3));
            }
        } else {
            historial.add(Paginas.etiqueta("La consulta global de auditoria esta reservada al administrador."
                    + " Los movimientos y asignaciones del bien si estan disponibles en sus pestanas."));
        }
        refrescar(historial);
    }

    private JPanel barraAccion(String texto, Icono.Tipo icono, Runnable accion) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(Botones.primario(texto, icono, accion));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        return panel;
    }

    private void refrescar(JPanel panel) {
        panel.revalidate();
        panel.repaint();
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void asignar() {
        List<Persona> personas = contexto.personas().activas();
        Campos.Selector<Persona> persona = Campos.selector(personas, Persona::nombreCompleto);
        Campos.Selector<TipoAsignacion> tipo = Campos.selector(Arrays.asList(TipoAsignacion.values()),
                TipoAsignacion::etiqueta);
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField acta = Campos.texto("Acta", 16);
        JTextField observaciones = Campos.texto("Observaciones", 22);
        Formulario formulario = new Formulario();
        formulario.campo("Persona", persona);
        formulario.campo("Tipo", tipo);
        formulario.campo("Fecha de entrega", fecha);
        formulario.campo("Acta", acta);
        formulario.campoAncho("Observaciones", observaciones);
        Dialogo.formulario(this, "Asignar bien", bien.codigoPatrimonial() + " · " + bien.nombre(), formulario,
                () -> {
                    if (persona.valor() == null) {
                        throw new com.ven911.sigep.exception.ValidacionException("Debe seleccionar la persona");
                    }
                    contexto.asignaciones().crear(bienId, persona.valor().id(), tipo.valor(),
                            Campos.fechaRequerida(fecha, "fecha de entrega"), Campos.texto(acta),
                            Campos.texto(observaciones));
                    recargar();
                    return true;
                });
    }

    private void trasladar() {
        Campos.Selector<Ubicacion> destino = Campos.selector(contexto.ubicaciones().activas(), Ubicacion::nombre);
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField motivo = Campos.texto("Motivo del traslado", 24);
        Formulario formulario = new Formulario();
        formulario.campo("Ubicacion destino", destino);
        formulario.campo("Fecha", fecha);
        formulario.campoAncho("Motivo", motivo);
        Dialogo.formulario(this, "Trasladar bien", bien.codigoPatrimonial(), formulario, () -> {
            if (destino.valor() == null) {
                throw new com.ven911.sigep.exception.ValidacionException("Debe seleccionar la ubicacion destino");
            }
            contexto.movimientos().registrar(bienId, TipoMovimiento.TRASLADO,
                    Campos.fechaRequerida(fecha, "fecha"), destino.valor().id(), null,
                    Campos.texto(motivo), null);
            recargar();
            return true;
        });
    }

    private void programarMantenimiento() {
        Campos.Selector<TipoMantenimiento> tipo = Campos.selector(Arrays.asList(TipoMantenimiento.values()),
                TipoMantenimiento::etiqueta);
        JTextField descripcion = Campos.texto("Descripcion", 24);
        JTextField proveedor = Campos.texto("Proveedor", 18);
        JTextField costo = Campos.texto("0,00", 10);
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        Formulario formulario = new Formulario();
        formulario.campo("Tipo", tipo);
        formulario.campo("Proveedor", proveedor);
        formulario.campo("Costo", costo);
        formulario.campo("Fecha programada", fecha);
        formulario.campoAncho("Descripcion", descripcion);
        Dialogo.formulario(this, "Programar mantenimiento", bien.codigoPatrimonial(), formulario, () -> {
            contexto.mantenimiento().programar(bienId, tipo.valor(), Campos.texto(descripcion),
                    Campos.texto(proveedor), Campos.leerDecimal(costo, "costo"),
                    Campos.leerFecha(fecha, "fecha programada"));
            recargar();
            return true;
        });
    }

    private void finalizarMantenimiento(Mantenimiento mantenimiento) {
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField resultado = Campos.texto("Resultado", 24);
        JTextField costo = Campos.texto("0,00", 10);
        Campos.Selector<CondicionFisica> condicion = Campos.selector(Arrays.asList(CondicionFisica.values()),
                CondicionFisica::etiqueta);
        Formulario formulario = new Formulario();
        formulario.campo("Fecha de ejecucion", fecha);
        formulario.campo("Costo final", costo);
        formulario.campo("Condicion final", condicion);
        formulario.campoAncho("Resultado", resultado);
        Dialogo.formulario(this, "Finalizar mantenimiento", bien.codigoPatrimonial(), formulario, () -> {
            contexto.mantenimiento().finalizar(mantenimiento.id(),
                    Campos.fechaRequerida(fecha, "fecha de ejecucion"), Campos.texto(resultado),
                    Campos.leerDecimal(costo, "costo"), condicion.valor());
            recargar();
            return true;
        });
    }

    private void inspeccionar() {
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField inspector = Campos.texto("Inspector", 20);
        Campos.Selector<CondicionFisica> condicion = Campos.selector(Arrays.asList(CondicionFisica.values()),
                CondicionFisica::etiqueta);
        Campos.Selector<ResultadoInspeccion> resultado = Campos.selector(
                Arrays.asList(ResultadoInspeccion.values()), ResultadoInspeccion::etiqueta);
        JTextField hallazgos = Campos.texto("Hallazgos", 24);
        JTextField proxima = Campos.texto("dd/mm/aaaa", 12);
        Formulario formulario = new Formulario();
        formulario.campo("Fecha", fecha);
        formulario.campo("Inspector", inspector);
        formulario.campo("Condicion", condicion);
        formulario.campo("Resultado", resultado);
        formulario.campo("Proxima inspeccion", proxima);
        formulario.campoAncho("Hallazgos", hallazgos);
        Dialogo.formulario(this, "Registrar inspeccion", bien.codigoPatrimonial(), formulario, () -> {
            contexto.inspecciones().registrar(bienId, Campos.fechaRequerida(fecha, "fecha"),
                    Campos.texto(inspector), condicion.valor(), Campos.texto(hallazgos), resultado.valor(),
                    Campos.leerFecha(proxima, "proxima inspeccion"));
            recargar();
            return true;
        });
    }

    private void prestar() {
        List<Persona> personas = contexto.personas().activas();
        Campos.Selector<Persona> persona = Campos.selector(personas, Persona::nombreCompleto);
        Campos.Selector<TipoPrestamo> tipo = Campos.selector(Arrays.asList(TipoPrestamo.values()),
                TipoPrestamo::etiqueta);
        JTextField inicio = Campos.texto("dd/mm/aaaa", 12);
        inicio.setText(Fechas.visual(LocalDate.now()));
        JTextField fin = Campos.texto("dd/mm/aaaa", 12);
        JTextField condiciones = Campos.texto("Condiciones", 24);
        Formulario formulario = new Formulario();
        formulario.campo("Persona", persona);
        formulario.campo("Tipo", tipo);
        formulario.campo("Fecha de inicio", inicio);
        formulario.campo("Devolucion prevista", fin);
        formulario.campoAncho("Condiciones", condiciones);
        Dialogo.formulario(this, "Prestamo o comodato", bien.codigoPatrimonial(), formulario, () -> {
            if (persona.valor() == null) {
                throw new com.ven911.sigep.exception.ValidacionException("Debe seleccionar la persona");
            }
            contexto.prestamos().solicitar(bienId, persona.valor().id(), tipo.valor(),
                    Campos.fechaRequerida(inicio, "fecha de inicio"),
                    Campos.fechaRequerida(fin, "devolucion prevista"), Campos.texto(condiciones), null);
            recargar();
            return true;
        });
    }

    private void devolverAsignacion(Asignacion asignacion) {
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField observaciones = Campos.texto("Observaciones", 22);
        Formulario formulario = new Formulario();
        formulario.campo("Fecha de devolucion", fecha);
        formulario.campoAncho("Observaciones", observaciones);
        Dialogo.formulario(this, "Cerrar asignacion", asignacion.personaNombre(), formulario, () -> {
            contexto.asignaciones().cerrar(asignacion.id(),
                    Campos.fechaRequerida(fecha, "fecha de devolucion"), Campos.texto(observaciones));
            recargar();
            return true;
        });
    }

    private void devolverPrestamo(Prestamo prestamo) {
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField observaciones = Campos.texto("Observaciones", 22);
        Formulario formulario = new Formulario();
        formulario.campo("Fecha de devolucion", fecha);
        formulario.campoAncho("Observaciones", observaciones);
        Dialogo.formulario(this, "Devolucion de prestamo", prestamo.personaNombre(), formulario, () -> {
            contexto.prestamos().devolver(prestamo.id(), Campos.fechaRequerida(fecha, "fecha de devolucion"),
                    Campos.texto(observaciones));
            recargar();
            return true;
        });
    }

    private void solicitarDesincorporacion() {
        Campos.Selector<MotivoDesincorporacion> motivo = Campos.selector(
                Arrays.asList(MotivoDesincorporacion.values()), MotivoDesincorporacion::etiqueta);
        JTextField descripcion = Campos.texto("Descripcion y soportes", 26);
        Formulario formulario = new Formulario();
        formulario.campo("Motivo", motivo);
        formulario.campoAncho("Descripcion", descripcion);
        Dialogo.formulario(this, "Solicitar desincorporacion", bien.codigoPatrimonial(), formulario, () -> {
            contexto.desincorporaciones().solicitar(bienId, motivo.valor(), Campos.texto(descripcion));
            recargar();
            return true;
        });
    }

    private void dictaminar(Desincorporacion desincorporacion, boolean rechazo) {
        String dictamen = JOptionPane.showInputDialog(this, "Dictamen u observacion:",
                rechazo ? "Rechazar desincorporacion" : "Aprobar desincorporacion",
                JOptionPane.QUESTION_MESSAGE);
        if (dictamen == null) {
            return;
        }
        try {
            if (rechazo) {
                contexto.desincorporaciones().rechazar(desincorporacion.id(), dictamen);
            } else {
                contexto.desincorporaciones().aprobar(desincorporacion.id(), dictamen);
            }
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void ejecutarDesincorporacion(Desincorporacion desincorporacion) {
        if (!Errores.confirmar(this, "El bien quedara desincorporado de forma definitiva. ¿Continuar?",
                "Ejecutar desincorporacion")) {
            return;
        }
        String dictamen = JOptionPane.showInputDialog(this, "Dictamen de ejecucion:", "Ejecutar",
                JOptionPane.QUESTION_MESSAGE);
        if (dictamen == null) {
            return;
        }
        ejecutar(() -> contexto.desincorporaciones().ejecutar(desincorporacion.id(), dictamen));
    }

    private void adjuntar(Integer expedienteId) {
        JFileChooser selector = new JFileChooser();
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        Campos.Selector<TipoDocumento> tipo = Campos.selector(Arrays.asList(TipoDocumento.values()),
                TipoDocumento::etiqueta);
        JTextField descripcion = Campos.texto("Descripcion", 24);
        Formulario formulario = new Formulario();
        formulario.campo("Tipo", tipo);
        formulario.campoAncho("Descripcion", descripcion);
        Dialogo.formulario(this, "Adjuntar documento", archivo.getName(), formulario, () -> {
            contexto.documentos().adjuntar(archivo.toPath(), bienId, expedienteId, tipo.valor(),
                    Campos.texto(descripcion));
            recargar();
            return true;
        });
    }

    private void cambiarFoto() {
        JFileChooser selector = new JFileChooser();
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        ejecutar(() -> contexto.documentos().adjuntarFotoPrincipal(bienId, selector.getSelectedFile().toPath()));
    }

    private void eliminarDocumento(Documento documento) {
        if (!Errores.confirmar(this, "¿Eliminar el documento " + documento.nombre() + "?",
                "Eliminar documento")) {
            return;
        }
        ejecutar(() -> contexto.documentos().eliminar(documento.id()));
    }

    private void abrirExpediente() {
        Campos.Selector<com.ven911.sigep.domain.TipoExpediente> tipo = Campos.selector(
                Arrays.asList(com.ven911.sigep.domain.TipoExpediente.values()),
                com.ven911.sigep.domain.TipoExpediente::etiqueta);
        JTextField asunto = Campos.texto("Asunto", 24);
        JTextField descripcion = Campos.texto("Descripcion", 24);
        Formulario formulario = new Formulario();
        formulario.campo("Tipo", tipo);
        formulario.campoAncho("Asunto", asunto);
        formulario.campoAncho("Descripcion", descripcion);
        Dialogo.formulario(this, "Abrir expediente", bien.codigoPatrimonial(), formulario, () -> {
            contexto.expedientes().abrir(bienId, tipo.valor(), Campos.texto(asunto), Campos.texto(descripcion));
            recargar();
            return true;
        });
    }

    private static String tamano(long bytes) {
        if (bytes > 1024 * 1024) {
            return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        }
        return String.format("%.0f KB", Math.max(1, bytes / 1024.0));
    }
}
