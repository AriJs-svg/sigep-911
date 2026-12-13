package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.ItemConfiguracion;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.Recargable;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Dialogo;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Formulario;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.components.ListaTarjetas;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/** Parametros institucionales y respaldos de la base de datos. */
public final class PanelConfiguracion extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final ListaTarjetas<ItemConfiguracion> parametros;
    private final ListaTarjetas<Path> respaldos;
    private final JLabel aviso = new JLabel(" ");

    public PanelConfiguracion(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 10));
        this.contexto = contexto;
        setOpaque(false);

        parametros = new ListaTarjetas<>(this::tarjetaParametro);
        respaldos = new ListaTarjetas<>(this::tarjetaRespaldo);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Tema.fuente(Font.BOLD, 12));
        tabs.addTab("Parametros", panelParametros());
        tabs.addTab("Respaldos", panelRespaldos());
        add(tabs, BorderLayout.CENTER);
        aviso.setFont(Tema.fuente(Font.PLAIN, 10));
        aviso.setForeground(Tema.SUAVE);
        add(aviso, BorderLayout.SOUTH);
        recargar();
    }

    private JPanel panelParametros() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(Paginas.etiqueta("Los cambios quedan registrados en la auditoria."));
        panel.add(barra, BorderLayout.NORTH);
        panel.add(parametros, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelRespaldos() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        Tarjeta barra = Paginas.barra();
        if (SesionActual.actual().puede(Permiso.RESPALDOS_GESTIONAR)) {
            barra.add(Botones.primario("Crear respaldo", Icono.Tipo.DOCUMENTO, this::crearRespaldo));
        }
        barra.add(Botones.secundario("Abrir carpeta", Icono.Tipo.UBICACION, this::abrirCarpeta));
        panel.add(barra, BorderLayout.NORTH);
        panel.add(respaldos, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void recargar() {
        parametros.mostrar(contexto.configuracion().listar());
        boolean puedeRespaldos = SesionActual.actual().puede(Permiso.RESPALDOS_GESTIONAR);
        respaldos.mostrar(puedeRespaldos ? contexto.respaldos().listar() : List.of());
    }

    private Tarjeta tarjetaParametro(ItemConfiguracion item) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel clave = new JLabel(item.clave());
        clave.setFont(Tema.fuente(Font.BOLD, 12));
        clave.setForeground(Tema.TEXTO);
        JLabel descripcion = new JLabel(item.descripcion() == null ? "Sin descripcion" : item.descripcion());
        descripcion.setFont(Tema.fuente(Font.PLAIN, 10));
        descripcion.setForeground(Tema.SUAVE);
        centro.add(clave);
        centro.add(descripcion);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setOpaque(false);
        JLabel valor = new JLabel(item.valor());
        valor.setFont(Tema.fuente(Font.BOLD, 11));
        valor.setForeground(Tema.AZUL);
        derecha.add(valor);
        if (SesionActual.actual().puede(Permiso.CONFIGURACION_ADMINISTRAR)
                && contexto.configuracion().esEditable(item.clave())) {
            derecha.add(Botones.pequeno("Editar", Icono.Tipo.EDITAR, () -> editar(item)));
        }
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        return tarjeta;
    }

    private Tarjeta tarjetaRespaldo(Path archivo) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(archivo.getFileName().toString());
        nombre.setFont(Tema.fuente(Font.BOLD, 12));
        nombre.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel(tamano(archivo) + " · " + modificado(archivo));
        detalle.setFont(Tema.fuente(Font.PLAIN, 10));
        detalle.setForeground(Tema.SUAVE);
        centro.add(nombre);
        centro.add(detalle);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        if (SesionActual.actual().puede(Permiso.RESPALDOS_GESTIONAR)) {
            acciones.add(Botones.pequeno("Restaurar", Icono.Tipo.ACTUALIZAR, () -> restaurar(archivo)));
        }
        tarjeta.add(acciones, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        return tarjeta;
    }

    private void editar(ItemConfiguracion item) {
        JTextField valor = Campos.texto("Valor", 24);
        valor.setText(item.valor());
        Formulario formulario = new Formulario();
        formulario.campoAncho(item.clave(), valor);
        formulario.nota(item.descripcion());
        Dialogo.formulario(this, "Editar parametro", item.clave(), formulario, () -> {
            contexto.configuracion().guardar(item.clave(), Campos.texto(valor));
            recargar();
            return true;
        });
    }

    private void crearRespaldo() {
        try {
            Path archivo = contexto.respaldos().crear();
            aviso.setText("Respaldo creado: " + archivo);
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void restaurar(Path archivo) {
        if (!Errores.confirmar(this, "Se reemplazara la base de datos y los documentos actuales por el contenido"
                + " del respaldo:\n" + archivo.getFileName()
                + "\n\nAntes de continuar se creara una copia de seguridad automatica."
                + "\n¿Desea restaurar este respaldo?", "Restaurar respaldo")) {
            return;
        }
        try {
            contexto.respaldos().restaurar(archivo);
            aviso.setText("Respaldo restaurado. Verifique los datos y reinicie la aplicacion si es necesario.");
            Errores.exito(this, "El respaldo fue restaurado correctamente.");
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void abrirCarpeta() {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(contexto.config().respaldosDir().toFile());
            }
        } catch (Exception e) {
            Errores.mostrar(this, e);
        }
    }

    private static String tamano(Path archivo) {
        try {
            long bytes = Files.size(archivo);
            if (bytes > 1024 * 1024) {
                return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
            }
            return String.format("%.0f KB", Math.max(1, bytes / 1024.0));
        } catch (Exception e) {
            return "—";
        }
    }

    private static String modificado(Path archivo) {
        try {
            LocalDateTime fecha = LocalDateTime.ofInstant(Files.getLastModifiedTime(archivo).toInstant(),
                    ZoneId.systemDefault());
            return com.ven911.sigep.util.Fechas.visual(fecha);
        } catch (Exception e) {
            return "—";
        }
    }
}
