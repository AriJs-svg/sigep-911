package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Categoria;
import com.ven911.sigep.domain.CondicionFisica;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.FormaAdquisicion;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.Titularidad;
import com.ven911.sigep.domain.Ubicacion;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.security.SesionActual;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.Recargable;
import com.ven911.sigep.ui.components.Botones;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Errores;
import com.ven911.sigep.ui.components.Formulario;
import com.ven911.sigep.ui.components.Icono;
import com.ven911.sigep.ui.components.Scroll;
import com.ven911.sigep.ui.components.Seccion;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Dinero;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Registro y edicion de un bien con formulario por secciones. */
public final class PanelBienForm extends JPanel implements Recargable {

    private final Navegador nav;
    private final ContextoApp contexto;
    private final Integer bienId;
    private Bien original;
    private boolean cargado;

    private final JTextField codigo = Campos.texto("911000000", 14);
    private final JTextField nombre = Campos.texto("Denominacion del bien", 24);
    private final JTextArea descripcion = Campos.area(3);
    private final JTextField marca = Campos.texto("Marca", 14);
    private final JTextField modelo = Campos.texto("Modelo", 14);
    private final JTextField serial = Campos.texto("Serial", 14);
    private final JTextField color = Campos.texto("Color", 12);
    private final JTextField material = Campos.texto("Material", 12);
    private final JTextField dimensiones = Campos.texto("Dimensiones", 12);
    private final JTextField fechaIngreso = Campos.texto("dd/mm/aaaa", 12);
    private final JTextField valor = Campos.texto("0,00", 12);
    private final JTextField numeroDocumento = Campos.texto("Numero de factura u orden", 16);
    private final JTextField proveedor = Campos.texto("Proveedor", 18);
    private final JTextArea observaciones = Campos.area(3);

    private final Campos.Selector<Categoria> categoria;
    private final Campos.Selector<EstadoBien> estado;
    private final Campos.Selector<CondicionFisica> condicion;
    private final Campos.Selector<String> moneda;
    private final Campos.Selector<FormaAdquisicion> forma;
    private final Campos.Selector<Titularidad> titularidad;
    private final Campos.Selector<Ubicacion> ubicacion;
    private final Campos.Selector<Persona> responsableUso;
    private final Campos.Selector<Persona> responsableAdmin;
    private final Campos.Selector<Persona> responsablePatrimonial;

    public PanelBienForm(Navegador nav, ContextoApp contexto, Integer bienId) {
        super(new BorderLayout(0, 14));
        this.nav = nav;
        this.contexto = contexto;
        this.bienId = bienId;
        setOpaque(false);

        List<Categoria> categorias = contexto.catalogos().activas();
        List<Ubicacion> ubicaciones = contexto.ubicaciones().activas();
        List<Persona> personas = contexto.personas().activas();
        categoria = Campos.selector(categorias, Categoria::nombre);
        estado = Campos.selector(Arrays.stream(EstadoBien.values())
                .filter(e -> e != EstadoBien.DESINCORPORADO).toList(), EstadoBien::etiqueta);
        condicion = Campos.selector(Arrays.asList(CondicionFisica.values()), CondicionFisica::etiqueta);
        moneda = Campos.selector(List.of("VES", "USD", "EUR"), m -> m);
        forma = Campos.selector(Arrays.asList(FormaAdquisicion.values()), FormaAdquisicion::etiqueta);
        titularidad = Campos.selector(Arrays.asList(Titularidad.values()), Titularidad::etiqueta);
        ubicacion = Campos.selectorOpcional(ubicaciones, Ubicacion::nombre, "Sin ubicacion asignada");
        responsableUso = Campos.selectorOpcional(personas, Persona::nombreCompleto, "Sin responsable de uso");
        responsableAdmin = Campos.selectorOpcional(personas, Persona::nombreCompleto,
                "Sin responsable administrativo");
        responsablePatrimonial = Campos.selectorOpcional(personas, Persona::nombreCompleto,
                "Sin responsable patrimonial");

        add(crearCabecera(), BorderLayout.NORTH);

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.add(seccionIdentificacion());
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(seccionClasificacion());
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(seccionAdquisicion());
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(seccionUbicacion());
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(seccionObservaciones());
        contenido.add(Box.createVerticalStrut(20));
        add(Scroll.vertical(contenido), BorderLayout.CENTER);

        if (bienId == null) {
            codigo.setText(contexto.bienes().sugerirCodigo());
            fechaIngreso.setText(com.ven911.sigep.util.Fechas.visual(LocalDate.now()));
        }
    }

    private JPanel crearCabecera() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(bienId == null ? "Nuevo bien inventariable" : "Edicion del bien");
        titulo.setFont(Tema.fuente(Font.BOLD, 17));
        titulo.setForeground(Tema.TEXTO);
        JLabel subtitulo = new JLabel("<html>Los campos se validan al guardar.<br>"
                + "Codigo patrimonial de 9 digitos: 3 + 2 + 4. Catalogo oficial pendiente.</html>");
        subtitulo.setFont(Tema.fuente(Font.PLAIN, 10));
        subtitulo.setForeground(Tema.SUAVE);
        textos.add(titulo);
        textos.add(subtitulo);
        tarjeta.add(textos, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(Botones.secundario("Cancelar", () -> nav.volver()));
        if (bienId == null) {
            acciones.add(Botones.secundario("Generar codigo", Icono.Tipo.ACTUALIZAR, this::generarCodigo));
        }
        JButton guardar = Botones.primario("Guardar bien", Icono.Tipo.CHECK, this::guardar);
        boolean permitido = bienId == null
                ? SesionActual.actual().puede(Permiso.BIENES_CREAR)
                : SesionActual.actual().puede(Permiso.BIENES_EDITAR);
        guardar.setVisible(permitido);
        acciones.add(guardar);
        tarjeta.add(acciones, BorderLayout.EAST);
        return tarjeta;
    }

    private Seccion seccionIdentificacion() {
        Formulario formulario = new Formulario();
        formulario.campo("Codigo patrimonial", codigo);
        formulario.campo("Nombre del bien", nombre);
        formulario.campoAncho("Descripcion", Campos.areaConScroll(descripcion));
        formulario.campo("Marca", marca);
        formulario.campo("Modelo", modelo);
        formulario.campo("Serial", serial);
        formulario.campo("Color", color);
        formulario.campo("Material", material);
        formulario.campo("Dimensiones", dimensiones);
        return Seccion.simple("Identificacion del bien", formulario);
    }

    private Seccion seccionClasificacion() {
        Formulario formulario = new Formulario();
        formulario.campo("Categoria", categoria);
        formulario.campo("Estado", estado);
        formulario.campo("Condicion fisica", condicion);
        formulario.nota("La categoria determina la clasificacion del catalogo. El estado Desincorporado solo se"
                + " alcanza mediante un expediente autorizado.");
        return Seccion.simple("Clasificacion y estado", formulario);
    }

    private Seccion seccionAdquisicion() {
        Formulario formulario = new Formulario();
        formulario.campo("Fecha de ingreso", fechaIngreso);
        formulario.campo("Valor de adquisicion", valor);
        formulario.campo("Moneda", moneda);
        formulario.campo("Forma de adquisicion", forma);
        formulario.campo("Documento de adquisicion", numeroDocumento);
        formulario.campo("Proveedor", proveedor);
        formulario.campo("Titularidad", titularidad);
        return Seccion.simple("Adquisicion y titularidad", formulario);
    }

    private Seccion seccionUbicacion() {
        Formulario formulario = new Formulario();
        formulario.campo("Ubicacion", ubicacion);
        formulario.campo("Responsable de uso", responsableUso);
        formulario.campo("Responsable administrativo", responsableAdmin);
        formulario.campo("Responsable patrimonial", responsablePatrimonial);
        formulario.nota("Los responsables de uso, administrativo y patrimonial son figuras de responsabilidad"
                + " sobre el bien, no perfiles de acceso al sistema.");
        return Seccion.simple("Ubicacion y responsables", formulario);
    }

    private Seccion seccionObservaciones() {
        Formulario formulario = new Formulario();
        formulario.campoAncho("Observaciones", Campos.areaConScroll(observaciones));
        return Seccion.simple("Observaciones", formulario);
    }

    private void generarCodigo() {
        try {
            codigo.setText(contexto.bienes().sugerirCodigo());
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    @Override
    public void recargar() {
        if (cargado) {
            return;
        }
        cargado = true;
        if (bienId == null) {
            return;
        }
        try {
            original = contexto.bienes().buscar(bienId);
            codigo.setText(original.codigoPatrimonial());
            nombre.setText(original.nombre());
            descripcion.setText(original.descripcion());
            marca.setText(original.marca());
            modelo.setText(original.modelo());
            serial.setText(original.serial());
            color.setText(original.color());
            material.setText(original.material());
            dimensiones.setText(original.dimensiones());
            fechaIngreso.setText(original.fechaIngreso() == null ? ""
                    : com.ven911.sigep.util.Fechas.visual(original.fechaIngreso()));
            valor.setText(Dinero.formatear(original.valorAdquisicion()));
            numeroDocumento.setText(original.numeroDocumentoAdquisicion());
            proveedor.setText(original.proveedor());
            observaciones.setText(original.observaciones());
            seleccionar(categoria, original.categoriaId());
            estado.seleccionar(original.estado());
            condicion.seleccionar(original.condicionFisica());
            moneda.seleccionar(original.moneda());
            forma.seleccionar(original.formaAdquisicion());
            titularidad.seleccionar(original.titularidad());
            ubicacion.seleccionar(buscarUbicacion(original.ubicacionId()));
            responsableUso.seleccionar(buscarPersona(original.responsableUsoId()));
            responsableAdmin.seleccionar(buscarPersona(original.responsableAdminId()));
            responsablePatrimonial.seleccionar(buscarPersona(original.responsablePatrimonialId()));
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private void guardar() {
        try {
            String codigoTexto = Campos.texto(codigo);
            String motivo = null;
            if (bienId != null && original != null && !codigoTexto.equals(original.codigoPatrimonial())) {
                motivo = JOptionPane.showInputDialog(this,
                        "Indique el motivo del cambio de codigo patrimonial:", "Cambio de codigo",
                        JOptionPane.QUESTION_MESSAGE);
                if (motivo == null) {
                    return;
                }
            }
            Bien.Builder builder = bienId == null ? Bien.nuevo() : original.comoBuilder();
            builder.id(bienId == null ? 0 : bienId)
                    .codigoPatrimonial(codigoTexto)
                    .nombre(Campos.texto(nombre))
                    .descripcion(Campos.texto(descripcion))
                    .marca(Campos.texto(marca))
                    .modelo(Campos.texto(modelo))
                    .serial(Campos.texto(serial))
                    .color(Campos.texto(color))
                    .material(Campos.texto(material))
                    .dimensiones(Campos.texto(dimensiones))
                    .fechaIngreso(Campos.fechaRequerida(fechaIngreso, "fecha de ingreso"))
                    .valorAdquisicion(valorDe(Campos.texto(valor)))
                    .moneda(moneda.valor())
                    .formaAdquisicion(forma.valor())
                    .numeroDocumentoAdquisicion(Campos.texto(numeroDocumento))
                    .proveedor(Campos.texto(proveedor))
                    .titularidad(titularidad.valor())
                    .estado(estado.valor())
                    .condicionFisica(condicion.valor())
                    .ubicacionId(ubicacion.valor() == null ? null : ubicacion.valor().id())
                    .responsableUsoId(responsableUso.valor() == null ? null : responsableUso.valor().id())
                    .responsableAdminId(responsableAdmin.valor() == null ? null : responsableAdmin.valor().id())
                    .responsablePatrimonialId(responsablePatrimonial.valor() == null
                            ? null : responsablePatrimonial.valor().id())
                    .fotoPrincipal(original == null ? null : original.fotoPrincipal())
                    .observaciones(Campos.texto(observaciones));
            Categoria categoriaSeleccionada = categoria.valor();
            if (categoriaSeleccionada != null) {
                builder.categoriaId(categoriaSeleccionada.id()).categoriaNombre(categoriaSeleccionada.nombre());
            }
            int id = contexto.bienes().guardar(builder.build(), motivo);
            Errores.exito(this, "El bien fue guardado correctamente.");
            nav.abrirFicha(id);
        } catch (RuntimeException e) {
            Errores.mostrar(this, e);
        }
    }

    private static BigDecimal valorDe(String texto) {
        if (texto == null || texto.isBlank()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(texto.replace(".", "").replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacionException("valor de adquisicion", "El valor ingresado no es numerico");
        }
    }

    private void seleccionar(Campos.Selector<Categoria> selector, int id) {
        for (int i = 0; i < selector.getItemCount(); i++) {
            Categoria item = selector.getItemAt(i);
            if (item != null && item.id() == id) {
                selector.setSelectedIndex(i);
                return;
            }
        }
    }

    private Ubicacion buscarUbicacion(Integer id) {
        if (id == null) {
            return null;
        }
        for (int i = 0; i < ubicacion.getItemCount(); i++) {
            Ubicacion item = ubicacion.getItemAt(i);
            if (item != null && item.id() == id) {
                return item;
            }
        }
        return null;
    }

    private Persona buscarPersona(Integer id) {
        if (id == null) {
            return null;
        }
        for (int i = 0; i < responsableUso.getItemCount(); i++) {
            Persona item = responsableUso.getItemAt(i);
            if (item != null && item.id() == id) {
                return item;
            }
        }
        return null;
    }
}
