package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Asignacion;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.EstadoAsignacion;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.TipoAsignacion;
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
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Asignaciones y actas de entrega. */
public final class PanelAsignaciones extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(22);
    private final Campos.Selector<EstadoAsignacion> estado = Campos.selectorOpcional(
            Arrays.asList(EstadoAsignacion.values()), EstadoAsignacion::etiqueta, "Todos los estados");
    private final ListaTarjetas<Asignacion> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelAsignaciones(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.contexto = contexto;
        setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        barra.add(estado);
        if (SesionActual.actual().puede(Permiso.ASIGNACIONES_CREAR)) {
            barra.add(Botones.primario("Nueva asignacion", Icono.Tipo.MAS, this::nueva));
        }
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        Paginas.conectarBusqueda(buscar, this::recargar);
        estado.addActionListener(e -> recargar());
        recargar();
    }

    @Override
    public void recargar() {
        lista.mostrar(contexto.asignaciones().listar(null, estado.valor(), Campos.texto(buscar)));
    }

    private Tarjeta tarjeta(Asignacion asignacion) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(asignacion.bienCodigo() + " · " + asignacion.bienNombre());
        titulo.setFont(Tema.fuente(Font.BOLD, 13));
        titulo.setForeground(Tema.TEXTO);
        JLabel persona = new JLabel(asignacion.personaNombre() + " · " + asignacion.tipo().etiqueta());
        persona.setFont(Tema.fuente(Font.PLAIN, 11));
        persona.setForeground(Tema.SUAVE);
        JLabel detalle = new JLabel("Entrega " + Fechas.visual(asignacion.fechaEntrega())
                + (asignacion.fechaDevolucion() == null ? "" : " · Devolucion "
                + Fechas.visual(asignacion.fechaDevolucion()))
                + (asignacion.actaNumero() == null ? "" : " · Acta " + asignacion.actaNumero()));
        detalle.setFont(Tema.fuente(Font.PLAIN, 10));
        detalle.setForeground(Tema.SUAVE);
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(2));
        centro.add(persona);
        centro.add(detalle);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(Paginas.estado(asignacion.estado().name(), asignacion.estado().etiqueta()));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        if (asignacion.estado() == EstadoAsignacion.PENDIENTE
                && SesionActual.actual().puede(Permiso.ASIGNACIONES_APROBAR)) {
            acciones.add(Botones.pequeno("Aprobar", Icono.Tipo.CHECK, () -> aprobar(asignacion)));
        }
        if (asignacion.estado() == EstadoAsignacion.VIGENTE
                && SesionActual.actual().puede(Permiso.ASIGNACIONES_CERRAR)) {
            acciones.add(Botones.pequeno("Devolver", Icono.Tipo.FLECHA, () -> devolver(asignacion)));
        }
        if (asignacion.estado() == EstadoAsignacion.PENDIENTE
                && SesionActual.actual().puede(Permiso.ASIGNACIONES_CERRAR)) {
            acciones.add(Botones.pequeno("Anular", Icono.Tipo.ELIMINAR, () -> anular(asignacion)));
        }
        derecha.add(acciones);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
        return tarjeta;
    }

    private void nueva() {
        List<Bien> bienes = contexto.bienes().buscar(FiltroBien.vacio()).stream()
                .filter(b -> b.estado() != com.ven911.sigep.domain.EstadoBien.DESINCORPORADO).toList();
        List<Persona> personas = contexto.personas().activas();
        Campos.Selector<Bien> bien = Campos.selector(bienes, b -> b.codigoPatrimonial() + " · " + b.nombre());
        Campos.Selector<Persona> persona = Campos.selector(personas, Persona::nombreCompleto);
        Campos.Selector<TipoAsignacion> tipo = Campos.selector(Arrays.asList(TipoAsignacion.values()),
                TipoAsignacion::etiqueta);
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField acta = Campos.texto("Numero de acta (opcional)", 16);
        JTextField observaciones = Campos.texto("Observaciones", 24);

        Formulario formulario = new Formulario();
        formulario.campo("Bien", bien);
        formulario.campo("Persona", persona);
        formulario.campo("Tipo de asignacion", tipo);
        formulario.campo("Fecha de entrega", fecha);
        formulario.campo("Acta", acta);
        formulario.campoAncho("Observaciones", observaciones);
        formulario.nota("Si su rol puede autorizar asignaciones, el registro quedara vigente de inmediato."
                + " De lo contrario quedara pendiente de revision.");

        Dialogo.formulario(this, "Nueva asignacion", "Entrega de un bien a un responsable",
                formulario, () -> {
                    Bien seleccionado = bien.valor();
                    Persona personaSeleccionada = persona.valor();
                    if (seleccionado == null || personaSeleccionada == null) {
                        throw new com.ven911.sigep.exception.ValidacionException(
                                "Debe seleccionar el bien y la persona");
                    }
                    contexto.asignaciones().crear(seleccionado.id(), personaSeleccionada.id(), tipo.valor(),
                            Campos.fechaRequerida(fecha, "fecha de entrega"), Campos.texto(acta),
                            Campos.texto(observaciones));
                    recargar();
                    return true;
                });
    }

    private void aprobar(Asignacion asignacion) {
        String acta = JOptionPane.showInputDialog(this, "Numero de acta:", asignacion.actaNumero());
        if (acta == null) {
            return;
        }
        try {
            contexto.asignaciones().aprobar(asignacion.id(), acta);
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void devolver(Asignacion asignacion) {
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField observaciones = Campos.texto("Observaciones de la devolucion", 24);
        Formulario formulario = new Formulario();
        formulario.campo("Fecha de devolucion", fecha);
        formulario.campoAncho("Observaciones", observaciones);
        Dialogo.formulario(this, "Cerrar asignacion", asignacion.bienCodigo() + " · "
                + asignacion.personaNombre(), formulario, () -> {
                    contexto.asignaciones().cerrar(asignacion.id(),
                            Campos.fechaRequerida(fecha, "fecha de devolucion"), Campos.texto(observaciones));
                    recargar();
                    return true;
                });
    }

    private void anular(Asignacion asignacion) {
        String motivo = JOptionPane.showInputDialog(this, "Motivo de la anulacion:");
        if (motivo == null) {
            return;
        }
        try {
            contexto.asignaciones().anular(asignacion.id(), motivo);
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }
}
