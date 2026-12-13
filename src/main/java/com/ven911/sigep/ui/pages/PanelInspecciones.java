package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.CondicionFisica;
import com.ven911.sigep.domain.Inspeccion;
import com.ven911.sigep.domain.ResultadoInspeccion;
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

/** Inspecciones y fiscalizacion de bienes. */
public final class PanelInspecciones extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(20);
    private final Campos.Selector<ResultadoInspeccion> resultado = Campos.selectorOpcional(
            Arrays.asList(ResultadoInspeccion.values()), ResultadoInspeccion::etiqueta, "Todos los resultados");
    private final ListaTarjetas<Inspeccion> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelInspecciones(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.contexto = contexto;
        setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        barra.add(resultado);
        if (SesionActual.actual().puede(Permiso.INSPECCIONES_GESTIONAR)) {
            barra.add(Botones.primario("Registrar inspeccion", Icono.Tipo.MAS, this::registrar));
        }
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        Paginas.conectarBusqueda(buscar, this::recargar);
        resultado.addActionListener(e -> recargar());
        recargar();
    }

    @Override
    public void recargar() {
        lista.mostrar(contexto.inspecciones().listar(null, resultado.valor(), Campos.texto(buscar)));
    }

    private Tarjeta tarjeta(Inspeccion inspeccion) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(inspeccion.bienCodigo() + " · " + inspeccion.bienNombre());
        titulo.setFont(Tema.fuente(Font.BOLD, 13));
        titulo.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel("Inspector: " + inspeccion.inspector() + " · Condicion "
                + inspeccion.condicionEncontrada().etiqueta());
        detalle.setFont(Tema.fuente(Font.PLAIN, 11));
        detalle.setForeground(Tema.SUAVE);
        JLabel hallazgos = new JLabel(inspeccion.hallazgos() == null ? "Sin hallazgos registrados"
                : inspeccion.hallazgos());
        hallazgos.setFont(Tema.fuente(Font.PLAIN, 10));
        hallazgos.setForeground(Tema.SUAVE);
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(2));
        centro.add(detalle);
        centro.add(hallazgos);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(Paginas.estado(inspeccion.resultado().name(), inspeccion.resultado().etiqueta()));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));
        JLabel fecha = new JLabel(Fechas.visual(inspeccion.fecha())
                + (inspeccion.proximaFecha() == null ? "" : " · Proxima " + Fechas.visual(inspeccion.proximaFecha())));
        fecha.setFont(Tema.fuente(Font.PLAIN, 10));
        fecha.setForeground(Tema.SUAVE);
        derecha.add(fecha);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        return tarjeta;
    }

    private void registrar() {
        List<Bien> bienes = contexto.bienes().buscar(FiltroBien.vacio()).stream()
                .filter(b -> b.estado() != com.ven911.sigep.domain.EstadoBien.DESINCORPORADO).toList();
        Campos.Selector<Bien> bien = Campos.selector(bienes, b -> b.codigoPatrimonial() + " · " + b.nombre());
        JTextField fecha = Campos.texto("dd/mm/aaaa", 12);
        fecha.setText(Fechas.visual(LocalDate.now()));
        JTextField inspector = Campos.texto("Nombre del inspector", 20);
        Campos.Selector<CondicionFisica> condicion = Campos.selector(Arrays.asList(CondicionFisica.values()),
                CondicionFisica::etiqueta);
        Campos.Selector<ResultadoInspeccion> resultadoInspeccion = Campos.selector(
                Arrays.asList(ResultadoInspeccion.values()), ResultadoInspeccion::etiqueta);
        JTextField hallazgos = Campos.texto("Hallazgos", 24);
        JTextField proxima = Campos.texto("dd/mm/aaaa", 12);

        Formulario formulario = new Formulario();
        formulario.campo("Bien", bien);
        formulario.campo("Fecha", fecha);
        formulario.campo("Inspector", inspector);
        formulario.campo("Condicion encontrada", condicion);
        formulario.campo("Resultado", resultadoInspeccion);
        formulario.campo("Proxima inspeccion", proxima);
        formulario.campoAncho("Hallazgos", hallazgos);
        formulario.nota("La inspeccion deja constancia de la condicion fisica del bien. Si el bien estaba"
                + " pendiente de inspeccion, el estado operativo se recalcula automaticamente.");

        Dialogo.formulario(this, "Registrar inspeccion", "Fiscalizacion del bien", formulario, () -> {
            Bien seleccionado = bien.valor();
            if (seleccionado == null) {
                throw new com.ven911.sigep.exception.ValidacionException("Debe seleccionar el bien");
            }
            contexto.inspecciones().registrar(seleccionado.id(), Campos.fechaRequerida(fecha, "fecha"),
                    Campos.texto(inspector), condicion.valor(), Campos.texto(hallazgos),
                    resultadoInspeccion.valor(), Campos.leerFecha(proxima, "proxima inspeccion"));
            recargar();
            return true;
        });
    }
}
