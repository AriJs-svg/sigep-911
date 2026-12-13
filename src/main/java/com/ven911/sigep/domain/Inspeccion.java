package com.ven911.sigep.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Inspeccion(
        int id,
        int bienId,
        String bienCodigo,
        String bienNombre,
        LocalDate fecha,
        String inspector,
        CondicionFisica condicionEncontrada,
        String hallazgos,
        ResultadoInspeccion resultado,
        LocalDate proximaFecha,
        String usuario,
        LocalDateTime creadoEn) {
}
