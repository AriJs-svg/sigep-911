package com.ven911.sigep.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Mantenimiento(
        int id,
        int bienId,
        String bienCodigo,
        String bienNombre,
        TipoMantenimiento tipo,
        String descripcion,
        String proveedor,
        BigDecimal costo,
        LocalDate fechaProgramada,
        LocalDate fechaEjecucion,
        EstadoMantenimiento estado,
        String resultado,
        String usuario,
        LocalDateTime creadoEn) {
}
