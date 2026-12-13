package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.CondicionFisica;
import com.ven911.sigep.domain.EstadoMantenimiento;
import com.ven911.sigep.domain.Mantenimiento;
import com.ven911.sigep.domain.TipoMantenimiento;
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
import com.ven911.sigep.util.Dinero;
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

/** Mantenimiento preventivo y correctivo. */
public final class PanelMantenimiento extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(20);
    private final Campos.Selector<EstadoMantenimiento> estado = Campos.selectorOpcional(
            Arrays.asList(EstadoMantenimiento.values()), EstadoMantenimiento::etiqueta, "Todos los estados");
    private final Campos.Selector<TipoMantenimiento> tipo = Campos.selectorOpcional(
            Arrays.asList(TipoMantenimiento.values()), TipoMantenimiento::etiqueta, "Todos los tipos");
    private final ListaTarjetas<Mantenimiento> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelMantenimiento(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.contexto = contexto;
        setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        barra.add(estado);
        barra.add(tipo);
        if (SesionActual.actual().puede(Permiso.MANTENIMIENTO_GESTIONAR)) {
            barra.add(Botones.primario("Programar mantenimiento", Icono.Tipo.MAS, this::programar));
        }
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        Paginas.conectarBusqueda(buscar, this::recargar);
        estado.addActionListener(e -> recargar());
        tipo.addActionListener(e -> recargar());
        recargar();
    }

    @Override
    public void recargar() {
        lista.mostrar(contexto.mantenimiento().listar(null, estado.valor(), tipo.valor(), Campos.texto(buscar)));
    }

    private Tarjeta tarjeta(Mantenimiento mantenimiento) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(mantenimiento.bienCodigo() + " · " + mantenimiento.bienNombre());
        titulo.setFont(Tema.fuente(Font.BOLD, 13));
        titulo.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel(mantenimiento.tipo().etiqueta() + " · " + mantenimiento.descripcion());
        detalle.setFont(Tema.fuente(Font.PLAIN, 11));
        detalle.setForeground(Tema.SUAVE);
        JLabel fechas = new JLabel("Programado " + Fechas.visual(mantenimiento.fechaProgramada())
                + (mantenimiento.fechaEjecucion() == null ? "" : " · Ejecutado "
                + Fechas.visual(mantenimiento.fechaEjecucion()))
                + " · Costo " + Dinero.formatear(mantenimiento.costo())
                + (mantenimiento.proveedor() == null ? "" : " · " + mantenimiento.proveedor()));
        fechas.setFont(Tema.fuente(Font.PLAIN, 10));
        fechas.setForeground(Tema.SUAVE);
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(2));
        centro.add(detalle);
        centro.add(fechas);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(Paginas.estado(mantenimiento.estado().name(), mantenimiento.estado().etiqueta()));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        if (SesionActual.actual().puede(Permiso.MANTENIMIENTO_GESTIONAR)) {
            if (mantenimiento.estado() == EstadoMantenimiento.PROGRAMADO) {
                acciones.add(Botones.pequeno("Iniciar", Icono.Tipo.FLECHA, () -> iniciar(mantenimiento)));
            }
            if (mantenimiento.estado() == EstadoMantenimiento.PROGRAMADO
                    || mantenimiento.estado() == EstadoMantenimiento.EN_PROCESO) {
                acciones.add(Botones.pequeno("Finalizar", Icono.Tipo.CHECK, () -> finalizar(mantenimiento)));
                acciones.add(Botones.pequeno("Cancelar", Icono.Tipo.ELIMINAR, () -> cancelar(mantenimiento)));
            }
        }
        derecha.add(acciones);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        return tarjeta;
    }

    private void programar() {
        List<Bien> bienes = contexto.bienes().buscar(FiltroBien.vacio()).stream()
                .filter(b -> b.estado() != com.ven911.sigep.domain.EstadoBien.DESINCORPORADO).toList();
        Campos.Selector<Bien> bien = Campos.selector(bienes, b -> b.codigoPatrimonial() + " · " + b.nombre());
        Campos.Selector<TipoMantenimiento> tipoMantenimiento = Campos.selector(
                Arrays.asList(TipoMantenimiento.values()), TipoMantenimiento::etiqueta);
        JTextField descripcion = Campos.texto("Descripcion del trabajo", 24);
        JTextField proveedor = Campos.texto("Proveedor o taller", 18);
        JTextField costo = Campos.texto("0,00", 10);
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));

        Formulario formulario = new Formulario();
        formulario.campo("Bien", bien);
        formulario.campo("Tipo", tipoMantenimiento);
        formulario.campo("Proveedor", proveedor);
        formulario.campo("Costo", costo);
        formulario.campo("Fecha programada", fecha);
        formulario.campoAncho("Descripcion", descripcion);
        formulario.nota("Al programar el mantenimiento, el bien pasa a estado En mantenimiento hasta que el"
                + " trabajo se finalice o se cancele.");

        Dialogo.formulario(this, "Programar mantenimiento", "Preventivo o correctivo", formulario, () -> {
            Bien seleccionado = bien.valor();
            if (seleccionado == null) {
                throw new com.ven911.sigep.exception.ValidacionException("Debe seleccionar el bien");
            }
            contexto.mantenimiento().programar(seleccionado.id(), tipoMantenimiento.valor(),
                    Campos.texto(descripcion), Campos.texto(proveedor), Campos.leerDecimal(costo, "costo"),
                    Campos.leerFecha(fecha, "fecha programada"));
            recargar();
            return true;
        });
    }

    private void iniciar(Mantenimiento mantenimiento) {
        try {
            contexto.mantenimiento().iniciar(mantenimiento.id());
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void finalizar(Mantenimiento mantenimiento) {
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField resultado = Campos.texto("Resultado del mantenimiento", 24);
        JTextField costo = Campos.texto("0,00", 10);
        costo.setText(mantenimiento.costo() == null ? "" : Dinero.formatear(mantenimiento.costo()));
        Campos.Selector<CondicionFisica> condicion = Campos.selector(Arrays.asList(CondicionFisica.values()),
                CondicionFisica::etiqueta);
        condicion.seleccionar(CondicionFisica.BUENO);
        Formulario formulario = new Formulario();
        formulario.campo("Fecha de ejecucion", fecha);
        formulario.campo("Costo final", costo);
        formulario.campo("Condicion final", condicion);
        formulario.campoAncho("Resultado", resultado);
        Dialogo.formulario(this, "Finalizar mantenimiento", mantenimiento.bienCodigo() + " · "
                + mantenimiento.bienNombre(), formulario, () -> {
                    contexto.mantenimiento().finalizar(mantenimiento.id(),
                            Campos.fechaRequerida(fecha, "fecha de ejecucion"), Campos.texto(resultado),
                            Campos.leerDecimal(costo, "costo"), condicion.valor());
                    recargar();
                    return true;
                });
    }

    private void cancelar(Mantenimiento mantenimiento) {
        String motivo = JOptionPane.showInputDialog(this, "Motivo de la cancelacion:");
        if (motivo == null) {
            return;
        }
        try {
            contexto.mantenimiento().cancelar(mantenimiento.id(), motivo);
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }
}
