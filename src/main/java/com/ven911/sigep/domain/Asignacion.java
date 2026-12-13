package com.ven911.sigep.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Asignacion(
        int id,
        int bienId,
        String bienCodigo,
        String bienNombre,
        int personaId,
        String personaNombre,
        TipoAsignacion tipo,
        LocalDate fechaEntrega,
        LocalDate fechaDevolucion,
        String actaNumero,
        EstadoAsignacion estado,
        String observaciones,
        String usuario,
        LocalDateTime creadoEn) {
}
