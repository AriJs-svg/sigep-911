package com.ven911.sigep.domain;

import java.time.LocalDateTime;

public record RegistroAuditoria(
        long id,
        String usuario,
        Rol rol,
        String accion,
        String entidad,
        Integer entidadId,
        String detalle,
        LocalDateTime fecha,
        String equipo) {
}
