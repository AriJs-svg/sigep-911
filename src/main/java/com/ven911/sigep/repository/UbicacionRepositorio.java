package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Ubicacion;
import com.ven911.sigep.util.Fechas;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class UbicacionRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT u.id, u.departamento_id, d.nombre AS departamento_nombre, s.nombre AS sede_nombre,
                   u.codigo, u.nombre, u.piso, u.referencia, u.activo
            FROM ubicacion u
            JOIN departamento d ON d.id = u.departamento_id
            JOIN sede s ON s.id = d.sede_id
            """;

    public UbicacionRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Ubicacion mapear(ResultSet rs) throws SQLException {
        return new Ubicacion(rs.getInt("id"), rs.getInt("departamento_id"),
                rs.getString("departamento_nombre"), rs.getString("sede_nombre"), rs.getString("codigo"),
                rs.getString("nombre"), rs.getString("piso"), rs.getString("referencia"),
                rs.getInt("activo") == 1);
    }

    public List<Ubicacion> listar() {
        return consultar(SELECT + " ORDER BY s.nombre, d.nombre, u.nombre", UbicacionRepositorio::mapear);
    }

    public List<Ubicacion> activas() {
        return consultar(SELECT + " WHERE u.activo = 1 ORDER BY s.nombre, d.nombre, u.nombre",
                UbicacionRepositorio::mapear);
    }

    public Optional<Ubicacion> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE u.id = ?", UbicacionRepositorio::mapear, id);
    }

    public boolean existeCodigo(int departamentoId, String codigo, Integer excluirId) {
        return consultarUno("SELECT id FROM ubicacion WHERE departamento_id = ? AND codigo = ? AND id <> ?",
                rs -> rs.getInt(1), departamentoId, codigo, excluirId == null ? -1 : excluirId).isPresent();
    }

    public int insertar(Ubicacion u) {
        return (int) insertar("""
                        INSERT INTO ubicacion (departamento_id, codigo, nombre, piso, referencia, activo, creado_en)
                        VALUES (?,?,?,?,?,?,?)
                        """, u.departamentoId(), u.codigo(), u.nombre(), u.piso(), u.referencia(), u.activo(),
                Fechas.texto(LocalDateTime.now()));
    }

    public void actualizar(Ubicacion u) {
        ejecutar("""
                UPDATE ubicacion SET departamento_id = ?, codigo = ?, nombre = ?, piso = ?, referencia = ?,
                       activo = ?, actualizado_en = ? WHERE id = ?
                """, u.departamentoId(), u.codigo(), u.nombre(), u.piso(), u.referencia(), u.activo(),
                Fechas.texto(LocalDateTime.now()), u.id());
    }
}
