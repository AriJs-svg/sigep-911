package com.ven911.sigep.domain;

import java.time.LocalDate;

public record Expediente(
        int id,
        String codigo,
        Integer bienId,
        String bienCodigo,
        TipoExpediente tipo,
        String asunto,
        String descripcion,
        EstadoExpediente estado,
        LocalDate fechaApertura,
        LocalDate fechaCierre,
        String usuario) {
}
