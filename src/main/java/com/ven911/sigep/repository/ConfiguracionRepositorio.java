package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.ItemConfiguracion;
import com.ven911.sigep.util.Fechas;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class ConfiguracionRepositorio extends RepositorioBase {

    public ConfiguracionRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    public List<ItemConfiguracion> listar() {
        return consultar("SELECT clave, valor, descripcion FROM configuracion ORDER BY clave",
                rs -> new ItemConfiguracion(rs.getString(1), rs.getString(2), rs.getString(3)));
    }

    public Optional<String> valor(String clave) {
        return consultarUno("SELECT valor FROM configuracion WHERE clave = ?", rs -> rs.getString(1), clave);
    }

    public String valor(String clave, String porDefecto) {
        return valor(clave).filter(v -> !v.isBlank()).orElse(porDefecto);
    }

    public int entero(String clave, int porDefecto) {
        try {
            return Integer.parseInt(valor(clave, String.valueOf(porDefecto)).trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }

    public void guardar(String clave, String valor, Integer usuarioId) {
        ejecutar("""
                INSERT INTO configuracion (clave, valor, actualizado_en, actualizado_por)
                VALUES (?,?,?,?)
                ON CONFLICT(clave) DO UPDATE SET valor = excluded.valor,
                       actualizado_en = excluded.actualizado_en,
                       actualizado_por = excluded.actualizado_por
                """, clave, valor, Fechas.texto(LocalDateTime.now()), usuarioId);
    }
}
