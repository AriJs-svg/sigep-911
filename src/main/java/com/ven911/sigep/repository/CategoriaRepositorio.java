package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Categoria;
import com.ven911.sigep.util.Fechas;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class CategoriaRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT c.id, c.codigo, c.nombre, c.padre_id, p.nombre AS padre_nombre,
                   c.vida_util_meses, c.descripcion, c.activo
            FROM categoria c LEFT JOIN categoria p ON p.id = c.padre_id
            """;

    public CategoriaRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Categoria mapear(ResultSet rs) throws SQLException {
        int padre = rs.getInt("padre_id");
        Integer padreId = rs.wasNull() ? null : padre;
        return new Categoria(rs.getInt("id"), rs.getString("codigo"), rs.getString("nombre"),
                padreId, rs.getString("padre_nombre"),
                enteroNulo(rs, "vida_util_meses"), rs.getString("descripcion"), rs.getInt("activo") == 1);
    }

    public List<Categoria> listar() {
        return consultar(SELECT + " ORDER BY c.nombre", CategoriaRepositorio::mapear);
    }

    public List<Categoria> activas() {
        return consultar(SELECT + " WHERE c.activo = 1 ORDER BY c.nombre", CategoriaRepositorio::mapear);
    }

    public Optional<Categoria> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE c.id = ?", CategoriaRepositorio::mapear, id);
    }

    public boolean existeCodigo(String codigo, Integer excluirId) {
        return consultarUno("SELECT id FROM categoria WHERE codigo = ? AND id <> ?",
                rs -> rs.getInt(1), codigo, excluirId == null ? -1 : excluirId).isPresent();
    }

    public boolean tieneBienes(int categoriaId) {
        return contar("SELECT COUNT(*) FROM bien WHERE categoria_id = ?", categoriaId) > 0;
    }

    public int insertar(Categoria c) {
        return (int) insertar("""
                        INSERT INTO categoria (codigo, nombre, padre_id, vida_util_meses, descripcion, activo, creado_en)
                        VALUES (?,?,?,?,?,?,?)
                        """, c.codigo(), c.nombre(), c.padreId(), c.vidaUtilMeses(), c.descripcion(),
                c.activo(), Fechas.texto(LocalDateTime.now()));
    }

    public void actualizar(Categoria c) {
        ejecutar("""
                UPDATE categoria SET codigo = ?, nombre = ?, padre_id = ?, vida_util_meses = ?,
                       descripcion = ?, activo = ? WHERE id = ?
                """, c.codigo(), c.nombre(), c.padreId(), c.vidaUtilMeses(), c.descripcion(), c.activo(), c.id());
    }

    public long contarBienes(int categoriaId) {
        return contar("SELECT COUNT(*) FROM bien WHERE categoria_id = ?", categoriaId);
    }
}
