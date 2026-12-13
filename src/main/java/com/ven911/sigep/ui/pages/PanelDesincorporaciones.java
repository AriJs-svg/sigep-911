package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Desincorporacion;
import com.ven911.sigep.domain.EstadoDesincorporacion;
import com.ven911.sigep.domain.MotivoDesincorporacion;
import com.ven911.sigep.repository.FiltroBien;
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
import com.ven911.sigep.util.Fechas;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Arrays;
import java.util.List;

/** Desincorporaciones con expediente, soportes y autorizacion. */
public final class PanelDesincorporaciones extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(24);
    private final Campos.Selector<EstadoDesincorporacion> estado = Campos.selectorOpcional(
            Arrays.asList(EstadoDesincorporacion.values()), EstadoDesincorporacion::etiqueta,
            "Todos los estados");
    private final ListaTarjetas<Desincorporacion> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelDesincorporaciones(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.contexto = contexto;
        setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        barra.add(estado);
        if (SesionActual.actual().puede(Permiso.DESINCORPORACIONES_SOLICITAR)) {
            barra.add(Botones.primario("Solicitar desincorporacion", Icono.Tipo.MAS, this::solicitar));
        }
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        Paginas.conectarBusqueda(buscar, this::recargar);
        estado.addActionListener(e -> recargar());
        recargar();
    }

    @Override
    public void recargar() {
        lista.mostrar(contexto.desincorporaciones().listar(estado.valor(), Campos.texto(buscar)));
    }

    private Tarjeta tarjeta(Desincorporacion desincorporacion) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(desincorporacion.bienCodigo() + " · " + desincorporacion.bienNombre());
        titulo.setFont(Tema.fuente(Font.BOLD, 13));
        titulo.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel("Motivo: " + desincorporacion.motivo().etiqueta()
                + " · Solicitado " + Fechas.visual(desincorporacion.fechaSolicitud())
                + (desincorporacion.expedienteCodigo() == null ? "" : " · Expediente "
                + desincorporacion.expedienteCodigo()));
        detalle.setFont(Tema.fuente(Font.PLAIN, 10));
        detalle.setForeground(Tema.SUAVE);
        JLabel dictamen = new JLabel(desincorporacion.dictamen() == null ? "Sin dictamen"
                : desincorporacion.dictamen());
        dictamen.setFont(Tema.fuente(Font.PLAIN, 10));
        dictamen.setForeground(Tema.SUAVE);
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(2));
        centro.add(detalle);
        centro.add(dictamen);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(Paginas.estado(desincorporacion.estado().name(), desincorporacion.estado().etiqueta()));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        if (SesionActual.actual().puede(Permiso.DESINCORPORACIONES_APROBAR)) {
            if (desincorporacion.estado() == EstadoDesincorporacion.SOLICITADA) {
                acciones.add(Botones.pequeno("Revisar", Icono.Tipo.DOCUMENTO, () -> dictaminar(desincorporacion,
                        "revision")));
            }
            if (desincorporacion.estado() == EstadoDesincorporacion.SOLICITADA
                    || desincorporacion.estado() == EstadoDesincorporacion.EN_REVISION) {
                acciones.add(Botones.pequeno("Aprobar", Icono.Tipo.CHECK,
                        () -> dictaminar(desincorporacion, "aprobacion")));
                acciones.add(Botones.pequeno("Rechazar", Icono.Tipo.ELIMINAR,
                        () -> dictaminar(desincorporacion, "rechazo")));
            }
            if (desincorporacion.estado() == EstadoDesincorporacion.APROBADA
                    && SesionActual.actual().puede(Permiso.BIENES_DESINCORPORAR)) {
                acciones.add(Botones.pequeno("Ejecutar", Icono.Tipo.FLECHA,
                        () -> dictaminar(desincorporacion, "ejecucion")));
            }
        }
        derecha.add(acciones);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
        return tarjeta;
    }

    private void solicitar() {
        List<Bien> bienes = contexto.bienes().buscar(FiltroBien.vacio()).stream()
                .filter(b -> b.estado() != com.ven911.sigep.domain.EstadoBien.DESINCORPORADO).toList();
        Campos.Selector<Bien> bien = Campos.selector(bienes, b -> b.codigoPatrimonial() + " · " + b.nombre());
        Campos.Selector<MotivoDesincorporacion> motivo = Campos.selector(
                Arrays.asList(MotivoDesincorporacion.values()), MotivoDesincorporacion::etiqueta);
        JTextField descripcion = Campos.texto("Descripcion, soportes y justificacion", 26);
        Formulario formulario = new Formulario();
        formulario.campo("Bien", bien);
        formulario.campo("Motivo", motivo);
        formulario.campoAncho("Descripcion y soportes", descripcion);
        formulario.nota("La solicitud abre un expediente y queda pendiente de revision y autorizacion."
                + " El bien no se elimina fisicamente; conserva su historial y su codigo no se reutiliza.");

        Dialogo.formulario(this, "Solicitar desincorporacion", "Proceso con soporte documental", formulario,
                () -> {
                    Bien seleccionado = bien.valor();
                    if (seleccionado == null) {
                        throw new com.ven911.sigep.exception.ValidacionException("Debe seleccionar el bien");
                    }
                    contexto.desincorporaciones().solicitar(seleccionado.id(), motivo.valor(),
                            Campos.texto(descripcion));
                    recargar();
                    return true;
                });
    }

    private void dictaminar(Desincorporacion desincorporacion, String accion) {
        String titulo = switch (accion) {
            case "revision" -> "Registrar revision";
            case "aprobacion" -> "Aprobar desincorporacion";
            case "rechazo" -> "Rechazar desincorporacion";
            default -> "Ejecutar desincorporacion";
        };
        if (accion.equals("ejecucion") && !Errores.confirmar(this,
                "La ejecucion marca el bien como desincorporado de forma definitiva y cierra el expediente."
                        + " ¿Desea continuar?", "Ejecutar desincorporacion")) {
            return;
        }
        String dictamen = JOptionPane.showInputDialog(this, "Dictamen u observacion:", titulo,
                JOptionPane.QUESTION_MESSAGE);
        if (dictamen == null) {
            return;
        }
        try {
            switch (accion) {
                case "revision" -> contexto.desincorporaciones().revisar(desincorporacion.id(), dictamen);
                case "aprobacion" -> contexto.desincorporaciones().aprobar(desincorporacion.id(), dictamen);
                case "rechazo" -> contexto.desincorporaciones().rechazar(desincorporacion.id(), dictamen);
                default -> contexto.desincorporaciones().ejecutar(desincorporacion.id(), dictamen);
            }
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }
}
