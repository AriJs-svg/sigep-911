package com.ven911.sigep.domain;

import java.time.LocalDateTime;

public record Documento(
        int id,
        Integer bienId,
        Integer expedienteId,
        Integer asignacionId,
        String nombre,
        TipoDocumento tipo,
        String ruta,
        String mime,
        long tamanoBytes,
        String descripcion,
        String subidoPor,
        LocalDateTime subidoEn) {

    public String tamanoLegible() {
        if (tamanoBytes < 1024) {
            return tamanoBytes + " B";
        }
        if (tamanoBytes < 1024 * 1024) {
            return String.format("%.1f KB", tamanoBytes / 1024.0);
        }
        return String.format("%.1f MB", tamanoBytes / (1024.0 * 1024.0));
    }
}
