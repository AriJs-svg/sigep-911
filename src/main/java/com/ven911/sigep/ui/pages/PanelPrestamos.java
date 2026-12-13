package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.EstadoPrestamo;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.Prestamo;
import com.ven911.sigep.domain.TipoPrestamo;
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

/** Prestamos y comodatos de bienes. */
public final class PanelPrestamos extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(20);
    private final Campos.Selector<EstadoPrestamo> estado = Campos.selectorOpcional(
            Arrays.asList(EstadoPrestamo.values()), EstadoPrestamo::etiqueta, "Todos los estados");
    private final ListaTarjetas<Prestamo> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelPrestamos(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.contexto = contexto;
        setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        barra.add(estado);
        if (SesionActual.actual().puede(Permiso.PRESTAMOS_CREAR)) {
            barra.add(Botones.primario("Nuevo prestamo", Icono.Tipo.MAS, this::solicitar));
        }
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        Paginas.conectarBusqueda(buscar, this::recargar);
        estado.addActionListener(e -> recargar());
        recargar();
    }

    @Override
    public void recargar() {
        lista.mostrar(contexto.prestamos().listar(null, estado.valor(), Campos.texto(buscar)));
    }

    private Tarjeta tarjeta(Prestamo prestamo) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(prestamo.bienCodigo() + " · " + prestamo.bienNombre());
        titulo.setFont(Tema.fuente(Font.BOLD, 13));
        titulo.setForeground(Tema.TEXTO);
        JLabel persona = new JLabel(prestamo.tipo().etiqueta() + " a " + prestamo.personaNombre());
        persona.setFont(Tema.fuente(Font.PLAIN, 11));
        persona.setForeground(Tema.SUAVE);
        JLabel fechas = new JLabel("Desde " + Fechas.visual(prestamo.fechaInicio())
                + " hasta " + Fechas.visual(prestamo.fechaFinPrevista())
                + (prestamo.fechaDevolucion() == null ? "" : " · Devuelto "
                + Fechas.visual(prestamo.fechaDevolucion())));
        fechas.setFont(Tema.fuente(Font.PLAIN, 10));
        fechas.setForeground(Tema.SUAVE);
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(2));
        centro.add(persona);
        centro.add(fechas);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(Paginas.estado(prestamo.estado().name(), prestamo.estado().etiqueta()));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        if (prestamo.estado() == EstadoPrestamo.SOLICITADO
                && SesionActual.actual().puede(Permiso.PRESTAMOS_APROBAR)) {
            acciones.add(Botones.pequeno("Aprobar", Icono.Tipo.CHECK, () -> aprobar(prestamo)));
        }
        if (prestamo.estado() == EstadoPrestamo.VIGENTE
                && SesionActual.actual().puede(Permiso.PRESTAMOS_CERRAR)) {
            acciones.add(Botones.pequeno("Devolver", Icono.Tipo.FLECHA, () -> devolver(prestamo)));
        }
        if (prestamo.estado() == EstadoPrestamo.SOLICITADO
                && SesionActual.actual().puede(Permiso.PRESTAMOS_CERRAR)) {
            acciones.add(Botones.pequeno("Cancelar", Icono.Tipo.ELIMINAR, () -> cancelar(prestamo)));
        }
        derecha.add(acciones);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
        return tarjeta;
    }

    private void solicitar() {
        List<Bien> bienes = contexto.bienes().buscar(FiltroBien.vacio()).stream()
                .filter(b -> b.estado() != com.ven911.sigep.domain.EstadoBien.DESINCORPORADO).toList();
        List<Persona> personas = contexto.personas().activas();
        Campos.Selector<Bien> bien = Campos.selector(bienes, b -> b.codigoPatrimonial() + " · " + b.nombre());
        Campos.Selector<Persona> persona = Campos.selector(personas, Persona::nombreCompleto);
        Campos.Selector<TipoPrestamo> tipo = Campos.selector(Arrays.asList(TipoPrestamo.values()),
                TipoPrestamo::etiqueta);
        JTextField inicio = Campos.texto("dd/mm/aaaa", 12);
        inicio.setText(Fechas.visual(LocalDate.now()));
        JTextField fin = Campos.texto("dd/mm/aaaa", 12);
        JTextField condiciones = Campos.texto("Condiciones del prestamo", 24);
        JTextField observaciones = Campos.texto("Observaciones", 24);

        Formulario formulario = new Formulario();
        formulario.campo("Bien", bien);
        formulario.campo("Persona", persona);
        formulario.campo("Tipo", tipo);
        formulario.campo("Fecha de inicio", inicio);
        formulario.campo("Devolucion prevista", fin);
        formulario.campoAncho("Condiciones", condiciones);
        formulario.campoAncho("Observaciones", observaciones);
        formulario.nota("Si su rol autoriza prestamos, el registro queda vigente de inmediato; de lo contrario"
                + " queda como solicitud pendiente.");

        Dialogo.formulario(this, "Nuevo prestamo o comodato", "Salida temporal de un bien", formulario, () -> {
            Bien bienSeleccionado = bien.valor();
            Persona personaSeleccionada = persona.valor();
            if (bienSeleccionado == null || personaSeleccionada == null) {
                throw new com.ven911.sigep.exception.ValidacionException(
                        "Debe seleccionar el bien y la persona");
            }
            contexto.prestamos().solicitar(bienSeleccionado.id(), personaSeleccionada.id(), tipo.valor(),
                    Campos.fechaRequerida(inicio, "fecha de inicio"),
                    Campos.fechaRequerida(fin, "devolucion prevista"), Campos.texto(condiciones),
                    Campos.texto(observaciones));
            recargar();
            return true;
        });
    }

    private void aprobar(Prestamo prestamo) {
        try {
            contexto.prestamos().aprobar(prestamo.id());
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void devolver(Prestamo prestamo) {
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField observaciones = Campos.texto("Observaciones", 24);
        Formulario formulario = new Formulario();
        formulario.campo("Fecha de devolucion", fecha);
        formulario.campoAncho("Observaciones", observaciones);
        Dialogo.formulario(this, "Devolucion", prestamo.bienCodigo() + " · " + prestamo.personaNombre(),
                formulario, () -> {
                    contexto.prestamos().devolver(prestamo.id(),
                            Campos.fechaRequerida(fecha, "fecha de devolucion"), Campos.texto(observaciones));
                    recargar();
                    return true;
                });
    }

    private void cancelar(Prestamo prestamo) {
        String motivo = JOptionPane.showInputDialog(this, "Motivo de la cancelacion:");
        if (motivo == null) {
            return;
        }
        try {
            contexto.prestamos().cancelar(prestamo.id(), motivo);
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }
}
