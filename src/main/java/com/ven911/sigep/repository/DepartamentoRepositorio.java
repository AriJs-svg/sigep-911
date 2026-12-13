package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Departamento;
import com.ven911.sigep.util.Fechas;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class DepartamentoRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT d.id, d.sede_id, s.nombre AS sede_nombre, d.codigo, d.nombre, d.descripcion, d.activo
            FROM departamento d JOIN sede s ON s.id = d.sede_id
            """;

    public DepartamentoRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Departamento mapear(ResultSet rs) throws SQLException {
        return new Departamento(rs.getInt("id"), rs.getInt("sede_id"), rs.getString("sede_nombre"),
                rs.getString("codigo"), rs.getString("nombre"), rs.getString("descripcion"),
                rs.getInt("activo") == 1);
    }

    public List<Departamento> listar() {
        return consultar(SELECT + " ORDER BY s.nombre, d.nombre", DepartamentoRepositorio::mapear);
    }

    public List<Departamento> porSede(int sedeId) {
        return consultar(SELECT + " WHERE d.sede_id = ? ORDER BY d.nombre", DepartamentoRepositorio::mapear, sedeId);
    }

    public Optional<Departamento> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE d.id = ?", DepartamentoRepositorio::mapear, id);
    }

    public boolean existeCodigo(int sedeId, String codigo, Integer excluirId) {
        return consultarUno("SELECT id FROM departamento WHERE sede_id = ? AND codigo = ? AND id <> ?",
                rs -> rs.getInt(1), sedeId, codigo, excluirId == null ? -1 : excluirId).isPresent();
    }

    public int insertar(Departamento d) {
        return (int) insertar("""
                        INSERT INTO departamento (sede_id, codigo, nombre, descripcion, activo, creado_en)
                        VALUES (?,?,?,?,?,?)
                        """, d.sedeId(), d.codigo(), d.nombre(), d.descripcion(), d.activo(),
                Fechas.texto(LocalDateTime.now()));
    }

    public void actualizar(Departamento d) {
        ejecutar("""
                UPDATE departamento SET sede_id = ?, codigo = ?, nombre = ?, descripcion = ?, activo = ?,
                       actualizado_en = ? WHERE id = ?
                """, d.sedeId(), d.codigo(), d.nombre(), d.descripcion(), d.activo(),
                Fechas.texto(LocalDateTime.now()), d.id());
    }
}
