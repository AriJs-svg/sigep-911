package com.ven911.sigep.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Desincorporacion(
        int id,
        int bienId,
        String bienCodigo,
        String bienNombre,
        Integer expedienteId,
        String expedienteCodigo,
        MotivoDesincorporacion motivo,
        String descripcion,
        LocalDate fechaSolicitud,
        EstadoDesincorporacion estado,
        String dictamen,
        String autorizadoPor,
        LocalDateTime fechaAutorizacion,
        String solicitante,
        LocalDateTime creadoEn) {
}
