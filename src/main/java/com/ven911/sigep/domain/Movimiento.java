package com.ven911.sigep.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Movimiento(
        int id,
        int bienId,
        String bienCodigo,
        String bienNombre,
        TipoMovimiento tipo,
        LocalDate fecha,
        Integer ubicacionOrigenId,
        String ubicacionOrigen,
        Integer ubicacionDestinoId,
        String ubicacionDestino,
        Integer personaOrigenId,
        String personaOrigen,
        Integer personaDestinoId,
        String personaDestino,
        String motivo,
        String referencia,
        String usuario,
        LocalDateTime creadoEn) {

    public String descripcionTrayecto() {
        if (tipo != TipoMovimiento.TRASLADO) {
            return motivo;
        }
        String desde = ubicacionOrigen == null ? "sin ubicacion" : ubicacionOrigen;
        String hasta = ubicacionDestino == null ? "sin ubicacion" : ubicacionDestino;
        return desde + "  ->  " + hasta;
    }
}
