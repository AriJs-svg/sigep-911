package com.ven911.sigep.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Bien publico inventariable. El codigo patrimonial tiene nueve digitos y no se
 * reutiliza: los cambios de codigo quedan en el historial del bien.
 */
public record Bien(
        int id,
        String codigoPatrimonial,
        String codigoAnterior,
        String nombre,
        String descripcion,
        int categoriaId,
        String categoriaNombre,
        String marca,
        String modelo,
        String serial,
        String color,
        String material,
        String dimensiones,
        LocalDate fechaIngreso,
        BigDecimal valorAdquisicion,
        String moneda,
        FormaAdquisicion formaAdquisicion,
        String numeroDocumentoAdquisicion,
        String proveedor,
        Titularidad titularidad,
        EstadoBien estado,
        CondicionFisica condicionFisica,
        Integer ubicacionId,
        String ubicacionNombre,
        String departamentoNombre,
        String sedeNombre,
        Integer responsableUsoId,
        String responsableUsoNombre,
        Integer responsableAdminId,
        String responsableAdminNombre,
        Integer responsablePatrimonialId,
        String responsablePatrimonialNombre,
        String observaciones,
        String fotoPrincipal,
        boolean activo,
        String creadoPor,
        LocalDateTime creadoEn,
        String actualizadoPor,
        LocalDateTime actualizadoEn) {

    public static Builder nuevo() {
        return new Builder();
    }

    public Builder comoBuilder() {
        Builder b = new Builder();
        b.id = id;
        b.codigoPatrimonial = codigoPatrimonial;
        b.codigoAnterior = codigoAnterior;
        b.nombre = nombre;
        b.descripcion = descripcion;
        b.categoriaId = categoriaId;
        b.categoriaNombre = categoriaNombre;
        b.marca = marca;
        b.modelo = modelo;
        b.serial = serial;
        b.color = color;
        b.material = material;
        b.dimensiones = dimensiones;
        b.fechaIngreso = fechaIngreso;
        b.valorAdquisicion = valorAdquisicion;
        b.moneda = moneda;
        b.formaAdquisicion = formaAdquisicion;
        b.numeroDocumentoAdquisicion = numeroDocumentoAdquisicion;
        b.proveedor = proveedor;
        b.titularidad = titularidad;
        b.estado = estado;
        b.condicionFisica = condicionFisica;
        b.ubicacionId = ubicacionId;
        b.ubicacionNombre = ubicacionNombre;
        b.departamentoNombre = departamentoNombre;
        b.sedeNombre = sedeNombre;
        b.responsableUsoId = responsableUsoId;
        b.responsableUsoNombre = responsableUsoNombre;
        b.responsableAdminId = responsableAdminId;
        b.responsableAdminNombre = responsableAdminNombre;
        b.responsablePatrimonialId = responsablePatrimonialId;
        b.responsablePatrimonialNombre = responsablePatrimonialNombre;
        b.observaciones = observaciones;
        b.fotoPrincipal = fotoPrincipal;
        b.activo = activo;
        b.creadoPor = creadoPor;
        b.creadoEn = creadoEn;
        b.actualizadoPor = actualizadoPor;
        b.actualizadoEn = actualizadoEn;
        return b;
    }

    public String ubicacionDescrita() {
        if (ubicacionNombre == null) {
            return "Sin ubicacion";
        }
        StringBuilder sb = new StringBuilder(ubicacionNombre);
        if (departamentoNombre != null) {
            sb.insert(0, departamentoNombre + " / ");
        }
        if (sedeNombre != null) {
            sb.insert(0, sedeNombre + " / ");
        }
        return sb.toString();
    }

    public String identificacion() {
        StringBuilder sb = new StringBuilder();
        if (marca != null && !marca.isBlank()) {
            sb.append(marca);
        }
        if (modelo != null && !modelo.isBlank()) {
            sb.append(sb.isEmpty() ? "" : " ").append(modelo);
        }
        return sb.isEmpty() ? "Sin marca ni modelo registrados" : sb.toString();
    }

    public static final class Builder {
        private int id;
        private String codigoPatrimonial;
        private String codigoAnterior;
        private String nombre;
        private String descripcion;
        private int categoriaId;
        private String categoriaNombre;
        private String marca;
        private String modelo;
        private String serial;
        private String color;
        private String material;
        private String dimensiones;
        private LocalDate fechaIngreso;
        private BigDecimal valorAdquisicion = BigDecimal.ZERO;
        private String moneda = "VES";
        private FormaAdquisicion formaAdquisicion = FormaAdquisicion.COMPRA;
        private String numeroDocumentoAdquisicion;
        private String proveedor;
        private Titularidad titularidad = Titularidad.PROPIO;
        private EstadoBien estado = EstadoBien.ACTIVO;
        private CondicionFisica condicionFisica = CondicionFisica.BUENO;
        private Integer ubicacionId;
        private String ubicacionNombre;
        private String departamentoNombre;
        private String sedeNombre;
        private Integer responsableUsoId;
        private String responsableUsoNombre;
        private Integer responsableAdminId;
        private String responsableAdminNombre;
        private Integer responsablePatrimonialId;
        private String responsablePatrimonialNombre;
        private String observaciones;
        private String fotoPrincipal;
        private boolean activo = true;
        private String creadoPor;
        private LocalDateTime creadoEn;
        private String actualizadoPor;
        private LocalDateTime actualizadoEn;

        public Builder id(int valor) { this.id = valor; return this; }
        public Builder codigoPatrimonial(String valor) { this.codigoPatrimonial = valor; return this; }
        public Builder codigoAnterior(String valor) { this.codigoAnterior = valor; return this; }
        public Builder nombre(String valor) { this.nombre = valor; return this; }
        public Builder descripcion(String valor) { this.descripcion = valor; return this; }
        public Builder categoriaId(int valor) { this.categoriaId = valor; return this; }
        public Builder categoriaNombre(String valor) { this.categoriaNombre = valor; return this; }
        public Builder marca(String valor) { this.marca = valor; return this; }
        public Builder modelo(String valor) { this.modelo = valor; return this; }
        public Builder serial(String valor) { this.serial = valor; return this; }
        public Builder color(String valor) { this.color = valor; return this; }
        public Builder material(String valor) { this.material = valor; return this; }
        public Builder dimensiones(String valor) { this.dimensiones = valor; return this; }
        public Builder fechaIngreso(LocalDate valor) { this.fechaIngreso = valor; return this; }
        public Builder valorAdquisicion(BigDecimal valor) { this.valorAdquisicion = valor; return this; }
        public Builder moneda(String valor) { this.moneda = valor; return this; }
        public Builder formaAdquisicion(FormaAdquisicion valor) { this.formaAdquisicion = valor; return this; }
        public Builder numeroDocumentoAdquisicion(String valor) { this.numeroDocumentoAdquisicion = valor; return this; }
        public Builder proveedor(String valor) { this.proveedor = valor; return this; }
        public Builder titularidad(Titularidad valor) { this.titularidad = valor; return this; }
        public Builder estado(EstadoBien valor) { this.estado = valor; return this; }
        public Builder condicionFisica(CondicionFisica valor) { this.condicionFisica = valor; return this; }
        public Builder ubicacionId(Integer valor) { this.ubicacionId = valor; return this; }
        public Builder ubicacionNombre(String valor) { this.ubicacionNombre = valor; return this; }
        public Builder departamentoNombre(String valor) { this.departamentoNombre = valor; return this; }
        public Builder sedeNombre(String valor) { this.sedeNombre = valor; return this; }
        public Builder responsableUsoId(Integer valor) { this.responsableUsoId = valor; return this; }
        public Builder responsableUsoNombre(String valor) { this.responsableUsoNombre = valor; return this; }
        public Builder responsableAdminId(Integer valor) { this.responsableAdminId = valor; return this; }
        public Builder responsableAdminNombre(String valor) { this.responsableAdminNombre = valor; return this; }
        public Builder responsablePatrimonialId(Integer valor) { this.responsablePatrimonialId = valor; return this; }
        public Builder responsablePatrimonialNombre(String valor) { this.responsablePatrimonialNombre = valor; return this; }
        public Builder observaciones(String valor) { this.observaciones = valor; return this; }
        public Builder fotoPrincipal(String valor) { this.fotoPrincipal = valor; return this; }
        public Builder activo(boolean valor) { this.activo = valor; return this; }
        public Builder creadoPor(String valor) { this.creadoPor = valor; return this; }
        public Builder creadoEn(LocalDateTime valor) { this.creadoEn = valor; return this; }
        public Builder actualizadoPor(String valor) { this.actualizadoPor = valor; return this; }
        public Builder actualizadoEn(LocalDateTime valor) { this.actualizadoEn = valor; return this; }

        public Bien build() {
            return new Bien(id, codigoPatrimonial, codigoAnterior, nombre, descripcion, categoriaId,
                    categoriaNombre, marca, modelo, serial, color, material, dimensiones, fechaIngreso,
                    valorAdquisicion, moneda, formaAdquisicion, numeroDocumentoAdquisicion, proveedor,
                    titularidad, estado, condicionFisica, ubicacionId, ubicacionNombre, departamentoNombre,
                    sedeNombre, responsableUsoId, responsableUsoNombre, responsableAdminId,
                    responsableAdminNombre, responsablePatrimonialId, responsablePatrimonialNombre,
                    observaciones, fotoPrincipal, activo, creadoPor, creadoEn, actualizadoPor, actualizadoEn);
        }
    }
}
