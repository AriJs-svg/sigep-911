package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.TipoResponsable;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.Recargable;
import com.ven911.sigep.ui.components.Avatar;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Dialogo;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Etiqueta;
import com.ven911.sigep.ui.components.Formulario;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.components.ListaTarjetas;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Arrays;

/** Personas y responsables de los bienes. */
public final class PanelPersonas extends JPanel implements Recargable {

    private final Navegador nav;
    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(24);
    private final ListaTarjetas<Persona> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelPersonas(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.nav = nav;
        this.contexto = contexto;
        setOpaque(false);

        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        if (SesionActual.actual().puede(Permiso.PERSONAS_GESTIONAR)) {
            barra.add(Botones.primario("Nueva persona", Icono.Tipo.MAS, () -> formulario(null)));
        }
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        Paginas.conectarBusqueda(buscar, this::recargar);
        recargar();
    }

    @Override
    public void recargar() {
        lista.mostrar(contexto.personas().listar(Campos.texto(buscar)));
    }

    private Tarjeta tarjeta(Persona persona) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        tarjeta.add(new Avatar(persona.iniciales(), 44), BorderLayout.WEST);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(persona.nombreCompleto());
        nombre.setFont(Tema.fuente(Font.BOLD, 13));
        nombre.setForeground(Tema.TEXTO);
        JLabel detalle = new JLabel("C.I. " + persona.cedula() + " · " + valor(persona.cargo()));
        detalle.setFont(Tema.fuente(Font.PLAIN, 11));
        detalle.setForeground(Tema.SUAVE);
        JLabel contacto = new JLabel(valor(persona.telefono()) + " · " + valor(persona.correo()));
        contacto.setFont(Tema.fuente(Font.PLAIN, 10));
        contacto.setForeground(Tema.SUAVE);
        centro.add(nombre);
        centro.add(Box.createVerticalStrut(2));
        centro.add(detalle);
        centro.add(contacto);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(Etiqueta.suave(persona.tipoResponsable().etiqueta()));
        etiquetas.add(persona.activo() ? Etiqueta.exito("Activa") : Etiqueta.peligro("Inactiva"));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        if (SesionActual.actual().puede(Permiso.PERSONAS_GESTIONAR)) {
            acciones.add(Botones.pequeno("Editar", Icono.Tipo.EDITAR, () -> formulario(persona)));
            if (persona.activo()) {
                acciones.add(Botones.pequeno("Desactivar", Icono.Tipo.ELIMINAR, () -> desactivar(persona)));
            }
        }
        derecha.add(acciones);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        return tarjeta;
    }

    private void formulario(Persona persona) {
        boolean nueva = persona == null;
        JTextField cedula = Campos.texto("V-12345678", 14);
        JTextField nombres = Campos.texto("Nombres", 16);
        JTextField apellidos = Campos.texto("Apellidos", 16);
        JTextField cargo = Campos.texto("Cargo o funcion", 16);
        JTextField telefono = Campos.texto("0414-0000000", 14);
        JTextField correo = Campos.texto("correo@institucion.gob.ve", 18);
        Campos.Selector<TipoResponsable> tipo = Campos.selector(Arrays.asList(TipoResponsable.values()),
                TipoResponsable::etiqueta);
        if (!nueva) {
            cedula.setText(persona.cedula());
            nombres.setText(persona.nombres());
            apellidos.setText(persona.apellidos());
            cargo.setText(persona.cargo());
            telefono.setText(persona.telefono());
            correo.setText(persona.correo());
            tipo.seleccionar(persona.tipoResponsable());
        }

        Formulario formulario = new Formulario();
        formulario.seccion("Datos personales");
        formulario.campo("Cedula", cedula);
        formulario.campo("Nombres", nombres);
        formulario.campo("Apellidos", apellidos);
        formulario.campo("Cargo", cargo);
        formulario.campo("Telefono", telefono);
        formulario.campo("Correo", correo);
        formulario.campo("Tipo de responsable", tipo);
        formulario.nota("El tipo de responsable describe la figura de responsabilidad sobre los bienes."
                + " No otorga acceso al sistema.");

        Dialogo.formulario(this, nueva ? "Nueva persona" : "Editar persona",
                "Registro de responsables de uso, administrativos y patrimoniales",
                formulario, () -> {
                    Persona guardada = new Persona(nueva ? 0 : persona.id(), Campos.texto(cedula),
                            Campos.texto(nombres), Campos.texto(apellidos), Campos.texto(cargo),
                            Campos.texto(telefono), Campos.texto(correo), tipo.valor(),
                            nueva || persona.activo());
                    contexto.personas().guardar(guardada);
                    recargar();
                    return true;
                });
    }

    private void desactivar(Persona persona) {
        if (!Errores.confirmar(this, "¿Desea desactivar a " + persona.nombreCompleto()
                + "? No podra asignarse a nuevos bienes.", "Desactivar persona")) {
            return;
        }
        try {
            contexto.personas().desactivar(persona.id());
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private static String valor(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }
}
