package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Rol;
import com.ven911.sigep.domain.Usuario;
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
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Arrays;

/** Administracion de usuarios y roles. */
public final class PanelUsuarios extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final ListaTarjetas<Usuario> lista = new ListaTarjetas<>(this::tarjeta);

    public PanelUsuarios(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 14));
        this.contexto = contexto;
        setOpaque(false);
        Tarjeta barra = Paginas.barra();
        barra.add(Botones.primario("Nuevo usuario", Icono.Tipo.MAS, () -> formulario(null)));
        barra.add(Paginas.etiqueta("Solo existen tres roles: Administrador, Jefe de Bienes y Asistente."));
        add(barra, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
        recargar();
    }

    @Override
    public void recargar() {
        lista.mostrar(contexto.usuarios().listar());
    }

    private Tarjeta tarjeta(Usuario usuario) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        tarjeta.add(new Avatar(usuario.iniciales(), 44,
                usuario.rol() == Rol.ADMINISTRADOR ? Tema.AZUL : Tema.ACENTO), BorderLayout.WEST);
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(usuario.nombreCompleto());
        nombre.setFont(Tema.fuente(Font.BOLD, 13));
        nombre.setForeground(Tema.TEXTO);
        JLabel cuenta = new JLabel("Usuario: " + usuario.usuario()
                + " · Ultimo acceso: " + valor(usuario.ultimoAcceso()));
        cuenta.setFont(Tema.fuente(Font.PLAIN, 10));
        cuenta.setForeground(Tema.SUAVE);
        centro.add(nombre);
        centro.add(cuenta);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(Etiqueta.info(usuario.rol().etiqueta()));
        etiquetas.add(usuario.activo() ? Etiqueta.exito("Activo") : Etiqueta.peligro("Inactivo"));
        derecha.add(etiquetas);
        derecha.add(Box.createVerticalStrut(8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        acciones.add(Botones.pequeno("Editar", Icono.Tipo.EDITAR, () -> formulario(usuario)));
        acciones.add(Botones.pequeno("Contrasena", Icono.Tipo.CANDADO, () -> restablecer(usuario)));
        if (usuario.activo() && usuario.id() != SesionActual.actual().usuario().id()) {
            acciones.add(Botones.pequeno("Desactivar", Icono.Tipo.ELIMINAR, () -> desactivar(usuario)));
        }
        derecha.add(acciones);
        tarjeta.add(derecha, BorderLayout.EAST);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
        return tarjeta;
    }

    private void formulario(Usuario usuario) {
        boolean nuevo = usuario == null;
        JTextField nombreUsuario = Campos.texto("usuario", 14);
        JTextField nombreCompleto = Campos.texto("Nombre y apellido", 22);
        Campos.Selector<Rol> rol = Campos.selector(Arrays.asList(Rol.values()), Rol::etiqueta);
        JPasswordField password = Campos.password(16);
        JPasswordField confirmacion = Campos.password(16);
        JCheckBox activo = new JCheckBox("Usuario activo");
        activo.setOpaque(false);
        activo.setSelected(nuevo || usuario.activo());
        if (!nuevo) {
            nombreUsuario.setText(usuario.usuario());
            nombreUsuario.setEnabled(false);
            nombreCompleto.setText(usuario.nombreCompleto());
            rol.seleccionar(usuario.rol());
        }
        Formulario formulario = new Formulario();
        formulario.campo("Usuario", nombreUsuario);
        formulario.campo("Nombre completo", nombreCompleto);
        formulario.campo("Rol", rol);
        if (nuevo) {
            formulario.campo("Contrasena", password);
            formulario.campo("Confirmar", confirmacion);
            formulario.campoAncho("", activo);
            formulario.nota("La contrasena debe tener al menos 8 caracteres con mayusculas, minusculas y numeros.");
        } else {
            formulario.campoAncho("", activo);
        }
        Dialogo.formulario(this, nuevo ? "Nuevo usuario" : "Editar usuario",
                "Los roles determinan los permisos dentro del sistema", formulario, () -> {
                    if (nuevo) {
                        contexto.usuarios().crear(Campos.texto(nombreUsuario), Campos.texto(nombreCompleto),
                                rol.valor(), Campos.texto(password), Campos.texto(confirmacion));
                    } else {
                        contexto.usuarios().actualizar(usuario.id(), Campos.texto(nombreCompleto), rol.valor(),
                                activo.isSelected());
                    }
                    recargar();
                    return true;
                });
    }

    private void restablecer(Usuario usuario) {
        JPasswordField nueva = Campos.password(16);
        JPasswordField confirmacion = Campos.password(16);
        Formulario formulario = new Formulario();
        formulario.campo("Nueva contrasena", nueva);
        formulario.campo("Confirmar", confirmacion);
        formulario.nota("El usuario debera cambiar esta contrasena en su proximo ingreso.");
        Dialogo.formulario(this, "Restablecer contrasena", usuario.usuario(), formulario, () -> {
            contexto.usuarios().restablecerPassword(usuario.id(), Campos.texto(nueva), Campos.texto(confirmacion));
            Errores.exito(this, "La contrasena fue restablecida.");
            return true;
        });
    }

    private void desactivar(Usuario usuario) {
        if (!Errores.confirmar(this, "¿Desea desactivar al usuario " + usuario.usuario() + "?",
                "Desactivar usuario")) {
            return;
        }
        try {
            contexto.usuarios().desactivar(usuario.id());
            recargar();
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private static String valor(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }
}
