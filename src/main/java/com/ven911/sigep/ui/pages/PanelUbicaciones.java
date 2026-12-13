package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Departamento;
import com.ven911.sigep.domain.Sede;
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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/** Sedes, departamentos y ubicaciones fisicas. */
public final class PanelUbicaciones extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final PanelSedes sedes;
    private final PanelDepartamentos departamentos;
    private final PanelUbicacionesFisicas ubicaciones;

    public PanelUbicaciones(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 10));
        this.contexto = contexto;
        setOpaque(false);
        sedes = new PanelSedes(contexto);
        departamentos = new PanelDepartamentos(contexto);
        ubicaciones = new PanelUbicacionesFisicas(contexto);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Tema.fuente(Font.BOLD, 12));
        tabs.addTab("Sedes", sedes);
        tabs.addTab("Departamentos", departamentos);
        tabs.addTab("Ubicaciones", ubicaciones);
        tabs.addChangeListener(e -> recargar());
        add(tabs, BorderLayout.CENTER);
        recargar();
    }

    @Override
    public void recargar() {
        sedes.recargar();
        departamentos.recargar();
        ubicaciones.recargar();
    }

    private static final class PanelSedes extends JPanel implements Recargable {
        private final ContextoApp contexto;
        private final ListaTarjetas<Sede> lista = new ListaTarjetas<>(this::tarjeta);

        private PanelSedes(ContextoApp contexto) {
            super(new BorderLayout(0, 12));
            this.contexto = contexto;
            setOpaque(false);
            Tarjeta barra = Paginas.barra();
            if (SesionActual.actual().puede(Permiso.UBICACIONES_GESTIONAR)) {
                barra.add(Botones.primario("Nueva sede", Icono.Tipo.MAS, () -> formulario(null)));
            }
            add(barra, BorderLayout.NORTH);
            add(lista, BorderLayout.CENTER);
            recargar();
        }

        @Override
        public void recargar() {
            lista.mostrar(contexto.sedes().listar());
        }

        private Tarjeta tarjeta(Sede sede) {
            Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            JLabel nombre = new JLabel(sede.nombre());
            nombre.setFont(Tema.fuente(Font.BOLD, 13));
            nombre.setForeground(Tema.TEXTO);
            JLabel detalle = new JLabel("Codigo " + sede.codigo() + " · " + valor(sede.direccion()));
            detalle.setFont(Tema.fuente(Font.PLAIN, 10));
            detalle.setForeground(Tema.SUAVE);
            JLabel telefono = new JLabel("Telefono: " + valor(sede.telefono()));
            telefono.setFont(Tema.fuente(Font.PLAIN, 10));
            telefono.setForeground(Tema.SUAVE);
            centro.add(nombre);
            centro.add(detalle);
            centro.add(telefono);
            tarjeta.add(centro, BorderLayout.CENTER);

            JPanel derecha = new JPanel();
            derecha.setOpaque(false);
            derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
            JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            etiquetas.setOpaque(false);
            etiquetas.add(sede.activo() ? Etiqueta.exito("Activa") : Etiqueta.peligro("Inactiva"));
            derecha.add(etiquetas);
            derecha.add(Box.createVerticalStrut(8));
            JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            acciones.setOpaque(false);
            if (SesionActual.actual().puede(Permiso.UBICACIONES_GESTIONAR)) {
                acciones.add(Botones.pequeno("Editar", Icono.Tipo.EDITAR, () -> formulario(sede)));
                if (sede.activo()) {
                    acciones.add(Botones.pequeno("Desactivar", Icono.Tipo.ELIMINAR, () -> desactivar(sede)));
                }
            }
            derecha.add(acciones);
            tarjeta.add(derecha, BorderLayout.EAST);
            tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
            return tarjeta;
        }

        private void formulario(Sede sede) {
            boolean nueva = sede == null;
            JTextField codigo = Campos.texto("SED-01", 10);
            JTextField nombre = Campos.texto("Nombre de la sede", 20);
            JTextField direccion = Campos.texto("Direccion", 24);
            JTextField telefono = Campos.texto("0251-0000000", 14);
            if (!nueva) {
                codigo.setText(sede.codigo());
                nombre.setText(sede.nombre());
                direccion.setText(sede.direccion());
                telefono.setText(sede.telefono());
            }
            Formulario formulario = new Formulario();
            formulario.campo("Codigo", codigo);
            formulario.campo("Nombre", nombre);
            formulario.campoAncho("Direccion", direccion);
            formulario.campo("Telefono", telefono);
            Dialogo.formulario(this, nueva ? "Nueva sede" : "Editar sede", "Estructura fisica institucional",
                    formulario, () -> {
                        contexto.sedes().guardar(new Sede(nueva ? 0 : sede.id(), Campos.texto(codigo),
                                Campos.texto(nombre), Campos.texto(direccion), Campos.texto(telefono),
                                nueva || sede.activo()));
                        recargar();
                        return true;
                    });
        }

        private void desactivar(Sede sede) {
            if (!Errores.confirmar(this, "¿Desea desactivar la sede " + sede.nombre() + "?",
                    "Desactivar sede")) {
                return;
            }
            try {
                contexto.sedes().desactivar(sede.id());
                recargar();
            } catch (RuntimeException e) {
                Errores.mostrar(this, e);
            }
        }
    }

    private static final class PanelDepartamentos extends JPanel implements Recargable {
        private final ContextoApp contexto;
        private final ListaTarjetas<Departamento> lista = new ListaTarjetas<>(this::tarjeta);

        private PanelDepartamentos(ContextoApp contexto) {
            super(new BorderLayout(0, 12));
            this.contexto = contexto;
            setOpaque(false);
            Tarjeta barra = Paginas.barra();
            if (SesionActual.actual().puede(Permiso.UBICACIONES_GESTIONAR)) {
                barra.add(Botones.primario("Nuevo departamento", Icono.Tipo.MAS, () -> formulario(null)));
            }
            add(barra, BorderLayout.NORTH);
            add(lista, BorderLayout.CENTER);
            recargar();
        }

        @Override
        public void recargar() {
            lista.mostrar(contexto.departamentos().listar());
        }

        private Tarjeta tarjeta(Departamento departamento) {
            Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            JLabel nombre = new JLabel(departamento.nombre());
            nombre.setFont(Tema.fuente(Font.BOLD, 13));
            nombre.setForeground(Tema.TEXTO);
            JLabel detalle = new JLabel("Codigo " + departamento.codigo() + " · Sede "
                    + departamento.sedeNombre());
            detalle.setFont(Tema.fuente(Font.PLAIN, 10));
            detalle.setForeground(Tema.SUAVE);
            JLabel descripcion = new JLabel(valor(departamento.descripcion()));
            descripcion.setFont(Tema.fuente(Font.PLAIN, 10));
            descripcion.setForeground(Tema.SUAVE);
            centro.add(nombre);
            centro.add(detalle);
            centro.add(descripcion);
            tarjeta.add(centro, BorderLayout.CENTER);

            JPanel derecha = new JPanel();
            derecha.setOpaque(false);
            derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
            JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            etiquetas.setOpaque(false);
            etiquetas.add(departamento.activo() ? Etiqueta.exito("Activo") : Etiqueta.peligro("Inactivo"));
            derecha.add(etiquetas);
            derecha.add(Box.createVerticalStrut(8));
            JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            acciones.setOpaque(false);
            if (SesionActual.actual().puede(Permiso.UBICACIONES_GESTIONAR)) {
                acciones.add(Botones.pequeno("Editar", Icono.Tipo.EDITAR, () -> formulario(departamento)));
                if (departamento.activo()) {
                    acciones.add(Botones.pequeno("Desactivar", Icono.Tipo.ELIMINAR,
                            () -> desactivar(departamento)));
                }
            }
            derecha.add(acciones);
            tarjeta.add(derecha, BorderLayout.EAST);
            tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
            return tarjeta;
        }

        private void formulario(Departamento departamento) {
            boolean nuevo = departamento == null;
            JTextField codigo = Campos.texto("DEP-01", 10);
            JTextField nombre = Campos.texto("Nombre del departamento", 20);
            JTextField descripcion = Campos.texto("Descripcion", 24);
            Campos.Selector<Sede> sede = Campos.selector(contexto.sedes().activas(), Sede::nombre);
            if (!nuevo) {
                codigo.setText(departamento.codigo());
                nombre.setText(departamento.nombre());
                descripcion.setText(departamento.descripcion());
                sede.seleccionar(contexto.sedes().activas().stream()
                        .filter(s -> s.id() == departamento.sedeId()).findFirst().orElse(null));
            }
            Formulario formulario = new Formulario();
            formulario.campo("Sede", sede);
            formulario.campo("Codigo", codigo);
            formulario.campo("Nombre", nombre);
            formulario.campoAncho("Descripcion", descripcion);
            Dialogo.formulario(this, nuevo ? "Nuevo departamento" : "Editar departamento",
                    "Organizacion interna de cada sede", formulario, () -> {
                        Sede seleccionada = sede.valor();
                        contexto.departamentos().guardar(new Departamento(nuevo ? 0 : departamento.id(),
                                seleccionada == null ? 0 : seleccionada.id(), null, Campos.texto(codigo),
                                Campos.texto(nombre), Campos.texto(descripcion), nuevo || departamento.activo()));
                        recargar();
                        return true;
                    });
        }

        private void desactivar(Departamento departamento) {
            if (!Errores.confirmar(this, "¿Desea desactivar el departamento " + departamento.nombre() + "?",
                    "Desactivar departamento")) {
                return;
            }
            try {
                contexto.departamentos().desactivar(departamento.id());
                recargar();
            } catch (RuntimeException e) {
                Errores.mostrar(this, e);
            }
        }
    }

    private static final class PanelUbicacionesFisicas extends JPanel implements Recargable {
        private final ContextoApp contexto;
        private final ListaTarjetas<Ubicacion> lista = new ListaTarjetas<>(this::tarjeta);

        private PanelUbicacionesFisicas(ContextoApp contexto) {
            super(new BorderLayout(0, 12));
            this.contexto = contexto;
            setOpaque(false);
            Tarjeta barra = Paginas.barra();
            if (SesionActual.actual().puede(Permiso.UBICACIONES_GESTIONAR)) {
                barra.add(Botones.primario("Nueva ubicacion", Icono.Tipo.MAS, () -> formulario(null)));
            }
            add(barra, BorderLayout.NORTH);
            add(lista, BorderLayout.CENTER);
            recargar();
        }

        @Override
        public void recargar() {
            lista.mostrar(contexto.ubicaciones().listar());
        }

        private Tarjeta tarjeta(Ubicacion ubicacion) {
            Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            JLabel nombre = new JLabel(ubicacion.nombre());
            nombre.setFont(Tema.fuente(Font.BOLD, 13));
            nombre.setForeground(Tema.TEXTO);
            JLabel detalle = new JLabel("Codigo " + ubicacion.codigo() + " · " + ubicacion.departamentoNombre()
                    + " · " + ubicacion.sedeNombre());
            detalle.setFont(Tema.fuente(Font.PLAIN, 10));
            detalle.setForeground(Tema.SUAVE);
            JLabel referencia = new JLabel("Piso " + valor(ubicacion.piso()) + " · "
                    + valor(ubicacion.referencia()));
            referencia.setFont(Tema.fuente(Font.PLAIN, 10));
            referencia.setForeground(Tema.SUAVE);
            centro.add(nombre);
            centro.add(detalle);
            centro.add(referencia);
            tarjeta.add(centro, BorderLayout.CENTER);

            JPanel derecha = new JPanel();
            derecha.setOpaque(false);
            derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
            JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            etiquetas.setOpaque(false);
            etiquetas.add(ubicacion.activo() ? Etiqueta.exito("Activa") : Etiqueta.peligro("Inactiva"));
            derecha.add(etiquetas);
            derecha.add(Box.createVerticalStrut(8));
            JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            acciones.setOpaque(false);
            if (SesionActual.actual().puede(Permiso.UBICACIONES_GESTIONAR)) {
                acciones.add(Botones.pequeno("Editar", Icono.Tipo.EDITAR, () -> formulario(ubicacion)));
                if (ubicacion.activo()) {
                    acciones.add(Botones.pequeno("Desactivar", Icono.Tipo.ELIMINAR,
                            () -> desactivar(ubicacion)));
                }
            }
            derecha.add(acciones);
            tarjeta.add(derecha, BorderLayout.EAST);
            tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
            return tarjeta;
        }

        private void formulario(Ubicacion ubicacion) {
            boolean nueva = ubicacion == null;
            JTextField codigo = Campos.texto("UBI-01", 10);
            JTextField nombre = Campos.texto("Nombre del espacio", 20);
            JTextField piso = Campos.texto("Piso o nivel", 10);
            JTextField referencia = Campos.texto("Referencia", 22);
            Campos.Selector<Departamento> departamento = Campos.selector(contexto.departamentos().listar(),
                    d -> d.nombre() + " · " + d.sedeNombre());
            if (!nueva) {
                codigo.setText(ubicacion.codigo());
                nombre.setText(ubicacion.nombre());
                piso.setText(ubicacion.piso());
                referencia.setText(ubicacion.referencia());
                departamento.seleccionar(contexto.departamentos().listar().stream()
                        .filter(d -> d.id() == ubicacion.departamentoId()).findFirst().orElse(null));
            }
            Formulario formulario = new Formulario();
            formulario.campo("Departamento", departamento);
            formulario.campo("Codigo", codigo);
            formulario.campo("Nombre", nombre);
            formulario.campo("Piso", piso);
            formulario.campoAncho("Referencia", referencia);
            Dialogo.formulario(this, nueva ? "Nueva ubicacion" : "Editar ubicacion",
                    "Espacios fisicos donde se encuentran los bienes", formulario, () -> {
                        Departamento seleccionado = departamento.valor();
                        contexto.ubicaciones().guardar(new Ubicacion(nueva ? 0 : ubicacion.id(),
                                seleccionado == null ? 0 : seleccionado.id(), null, null, Campos.texto(codigo),
                                Campos.texto(nombre), Campos.texto(piso), Campos.texto(referencia),
                                nueva || ubicacion.activo()));
                        recargar();
                        return true;
                    });
        }

        private void desactivar(Ubicacion ubicacion) {
            if (!Errores.confirmar(this, "¿Desea desactivar la ubicacion " + ubicacion.nombre() + "?",
                    "Desactivar ubicacion")) {
                return;
            }
            try {
                contexto.ubicaciones().desactivar(ubicacion.id());
                recargar();
            } catch (RuntimeException e) {
                Errores.mostrar(this, e);
            }
        }
    }

    private static String valor(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }
}
