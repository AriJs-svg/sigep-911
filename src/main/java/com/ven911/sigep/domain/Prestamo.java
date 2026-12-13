package com.ven911.sigep.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Prestamo(
        int id,
        int bienId,
        String bienCodigo,
        String bienNombre,
        int personaId,
        String personaNombre,
        TipoPrestamo tipo,
        LocalDate fechaInicio,
        LocalDate fechaFinPrevista,
        LocalDate fechaDevolucion,
        EstadoPrestamo estado,
        String condiciones,
        String observaciones,
        String usuario,
        LocalDateTime creadoEn) {

    public boolean vencido(LocalDate hoy) {
        return estado == EstadoPrestamo.VIGENTE && fechaFinPrevista != null && fechaFinPrevista.isBefore(hoy);
    }
}
