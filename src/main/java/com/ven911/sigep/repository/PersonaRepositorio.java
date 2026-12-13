package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Persona;
import com.ven911.sigep.domain.TipoResponsable;
import com.ven911.sigep.util.Fechas;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class PersonaRepositorio extends RepositorioBase {

    private static final String SELECT = """
            SELECT id, cedula, nombres, apellidos, cargo, telefono, correo, tipo_responsable, activo
            FROM persona
            """;

    public PersonaRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Persona mapear(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo_responsable");
        return new Persona(
                rs.getInt("id"),
                rs.getString("cedula"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("cargo"),
                rs.getString("telefono"),
                rs.getString("correo"),
                tipo == null ? null : TipoResponsable.valueOf(tipo),
                rs.getInt("activo") == 1);
    }

    public List<Persona> listar(String filtro) {
        String patron = filtro == null ? "" : filtro.trim();
        return consultar(SELECT + """
                 WHERE (? = '' OR cedula LIKE ? OR nombres LIKE ? OR apellidos LIKE ?)
                 ORDER BY apellidos, nombres
                """, PersonaRepositorio::mapear, patron, "%" + patron + "%", "%" + patron + "%", "%" + patron + "%");
    }

    public List<Persona> activas() {
        return consultar(SELECT + " WHERE activo = 1 ORDER BY apellidos, nombres", PersonaRepositorio::mapear);
    }

    public Optional<Persona> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE id = ?", PersonaRepositorio::mapear, id);
    }

    public boolean existeCedula(String cedula, Integer excluirId) {
        return consultarUno("SELECT id FROM persona WHERE cedula = ? AND id <> ?",
                rs -> rs.getInt(1), cedula, excluirId == null ? -1 : excluirId).isPresent();
    }

    public int insertar(Persona p) {
        return (int) insertar("""
                        INSERT INTO persona (cedula, nombres, apellidos, cargo, telefono, correo,
                                             tipo_responsable, activo, creado_en)
                        VALUES (?,?,?,?,?,?,?,?,?)
                        """,
                p.cedula(), p.nombres(), p.apellidos(), p.cargo(), p.telefono(), p.correo(),
                p.tipoResponsable(), p.activo(), Fechas.texto(LocalDateTime.now()));
    }

    public void actualizar(Persona p) {
        ejecutar("""
                UPDATE persona SET cedula = ?, nombres = ?, apellidos = ?, cargo = ?, telefono = ?,
                       correo = ?, tipo_responsable = ?, activo = ?, actualizado_en = ?
                WHERE id = ?
                """, p.cedula(), p.nombres(), p.apellidos(), p.cargo(), p.telefono(), p.correo(),
                p.tipoResponsable(), p.activo(), Fechas.texto(LocalDateTime.now()), p.id());
    }

    public long contar() {
        return contar("SELECT COUNT(*) FROM persona WHERE activo = 1");
    }
}
