package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Movimiento;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.TipoMovimiento;
import com.ven911.sigep.domain.Ubicacion;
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
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Movimientos y traslados de bienes. */
public final class PanelMovimientos extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(13);
    private final Campos.Selector<TipoMovimiento> tipo = Campos.selectorOpcional(
            Arrays.asList(TipoMovimiento.values()), TipoMovimiento::etiqueta, "Todos los tipos");
    private final JTextField desde = Campos.texto("dd/mm/aaaa", 8);
    { desde.setPreferredSize(new Dimension(96, 34)); }
    private final JTextField hasta = Campos.texto("dd/mm/aaaa", 8);
    { hasta.setPreferredSize(new Dimension(96, 34)); }
    private final ListaTarjetas<Movimiento> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelMovimientos(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.contexto = contexto;
        setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        barra.add(tipo);
        barra.add(Paginas.etiqueta("Desde"));
        barra.add(desde);
        barra.add(Paginas.etiqueta("Hasta"));
        barra.add(hasta);
        if (SesionActual.actual().puede(Permiso.MOVIMIENTOS_REGISTRAR)) {
            barra.add(Botones.primario("Registrar movimiento", Icono.Tipo.MAS, this::nuevo));
        }
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        Paginas.conectarBusqueda(buscar, this::recargar);
        tipo.addActionListener(e -> recargar());
        desde.addActionListener(e -> recargar());
        hasta.addActionListener(e -> recargar());
        recargar();
    }

    @Override
    public void recargar() {
        LocalDate f1 = Campos.leerFecha(desde, "fecha desde");
        LocalDate f2 = Campos.leerFecha(hasta, "fecha hasta");
        lista.mostrar(contexto.movimientos().listar(null, tipo.valor(), f1, f2, Campos.texto(buscar)));
    }

    private Tarjeta tarjeta(Movimiento movimiento) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(movimiento.tipo().etiqueta() + " · " + movimiento.bienCodigo()
                + " · " + movimiento.bienNombre());
        titulo.setFont(Tema.fuente(Font.BOLD, 13));
        titulo.setForeground(Tema.TEXTO);
        JLabel ruta = new JLabel(origen(movimiento) + " → " + destino(movimiento));
        ruta.setFont(Tema.fuente(Font.PLAIN, 11));
        ruta.setForeground(Tema.SUAVE);
        JLabel detalle = new JLabel(movimiento.motivo()
                + (movimiento.referencia() == null ? "" : " · Ref. " + movimiento.referencia())
                + " · " + movimiento.usuario());
        detalle.setFont(Tema.fuente(Font.PLAIN, 10));
        detalle.setForeground(Tema.SUAVE);
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(2));
        centro.add(ruta);
        centro.add(detalle);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        derecha.setOpaque(false);
        JLabel fecha = new JLabel(Fechas.visual(movimiento.fecha()));
        fecha.setFont(Tema.fuente(Font.BOLD, 11));
        fecha.setForeground(Tema.AZUL);
        derecha.add(fecha);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));
        return tarjeta;
    }

    private static String origen(Movimiento movimiento) {
        return movimiento.ubicacionOrigen() != null ? movimiento.ubicacionOrigen()
                : movimiento.personaOrigen() != null ? movimiento.personaOrigen() : "—";
    }

    private static String destino(Movimiento movimiento) {
        return movimiento.ubicacionDestino() != null ? movimiento.ubicacionDestino()
                : movimiento.personaDestino() != null ? movimiento.personaDestino() : "—";
    }

    private void nuevo() {
        List<Bien> bienes = contexto.bienes().buscar(FiltroBien.vacio()).stream()
                .filter(b -> b.estado() != com.ven911.sigep.domain.EstadoBien.DESINCORPORADO).toList();
        List<Ubicacion> ubicaciones = contexto.ubicaciones().activas();
        List<Persona> personas = contexto.personas().activas();
        List<TipoMovimiento> tipos = Arrays.stream(TipoMovimiento.values())
                .filter(t -> t != TipoMovimiento.CAMBIO_CODIGO && t != TipoMovimiento.DESINCORPORACION)
                .toList();
        Campos.Selector<Bien> bien = Campos.selector(bienes, b -> b.codigoPatrimonial() + " · " + b.nombre());
        Campos.Selector<TipoMovimiento> tipoMovimiento = Campos.selector(tipos, TipoMovimiento::etiqueta);
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        Campos.Selector<Ubicacion> destinoUbicacion = Campos.selectorOpcional(ubicaciones, Ubicacion::nombre,
                "Sin cambio de ubicacion");
        Campos.Selector<Persona> destinoPersona = Campos.selectorOpcional(personas, Persona::nombreCompleto,
                "Sin persona destino");
        JTextField motivo = Campos.texto("Motivo del movimiento", 24);
        JTextField referencia = Campos.texto("Documento o referencia", 16);

        Formulario formulario = new Formulario();
        formulario.campo("Bien", bien);
        formulario.campo("Tipo de movimiento", tipoMovimiento);
        formulario.campo("Fecha", fecha);
        formulario.campo("Ubicacion destino", destinoUbicacion);
        formulario.campo("Persona destino", destinoPersona);
        formulario.campo("Referencia", referencia);
        formulario.campoAncho("Motivo", motivo);
        formulario.nota("Los movimientos de traslado actualizan la ubicacion actual del bien. Los cambios de"
                + " codigo y las desincorporaciones se generan desde sus modulos especificos.");

        Dialogo.formulario(this, "Registrar movimiento", "Trazabilidad de la ubicacion y responsabilidad",
                formulario, () -> {
                    Bien seleccionado = bien.valor();
                    if (seleccionado == null) {
                        throw new com.ven911.sigep.exception.ValidacionException(
                                "Debe seleccionar el bien");
                    }
                    contexto.movimientos().registrar(seleccionado.id(), tipoMovimiento.valor(),
                            Campos.fechaRequerida(fecha, "fecha del movimiento"),
                            destinoUbicacion.valor() == null ? null : destinoUbicacion.valor().id(),
                            destinoPersona.valor() == null ? null : destinoPersona.valor().id(),
                            Campos.texto(motivo), Campos.texto(referencia));
                    recargar();
                    return true;
                });
    }
}
