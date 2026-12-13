package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Sede;
import com.ven911.sigep.util.Fechas;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class SedeRepositorio extends RepositorioBase {

    private static final String SELECT = "SELECT id, codigo, nombre, direccion, telefono, activo FROM sede";

    public SedeRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Sede mapear(ResultSet rs) throws SQLException {
        return new Sede(rs.getInt("id"), rs.getString("codigo"), rs.getString("nombre"),
                rs.getString("direccion"), rs.getString("telefono"), rs.getInt("activo") == 1);
    }

    public List<Sede> listar() {
        return consultar(SELECT + " ORDER BY nombre", SedeRepositorio::mapear);
    }

    public List<Sede> activas() {
        return consultar(SELECT + " WHERE activo = 1 ORDER BY nombre", SedeRepositorio::mapear);
    }

    public Optional<Sede> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE id = ?", SedeRepositorio::mapear, id);
    }

    public boolean existeCodigo(String codigo, Integer excluirId) {
        return consultarUno("SELECT id FROM sede WHERE codigo = ? AND id <> ?",
                rs -> rs.getInt(1), codigo, excluirId == null ? -1 : excluirId).isPresent();
    }

    public int insertar(Sede s) {
        return (int) insertar("""
                        INSERT INTO sede (codigo, nombre, direccion, telefono, activo, creado_en)
                        VALUES (?,?,?,?,?,?)
                        """, s.codigo(), s.nombre(), s.direccion(), s.telefono(), s.activo(),
                Fechas.texto(LocalDateTime.now()));
    }

    public void actualizar(Sede s) {
        ejecutar("""
                UPDATE sede SET codigo = ?, nombre = ?, direccion = ?, telefono = ?, activo = ?,
                       actualizado_en = ? WHERE id = ?
                """, s.codigo(), s.nombre(), s.direccion(), s.telefono(), s.activo(),
                Fechas.texto(LocalDateTime.now()), s.id());
    }
}
