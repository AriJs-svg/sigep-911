package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.CondicionFisica;
import com.ven911.sigep.domain.EstadoBien;
import com.ven911.sigep.domain.FormaAdquisicion;
import com.ven911.sigep.domain.Titularidad;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.util.Fechas;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class BienRepositorio extends RepositorioBase {

    public record CambioCodigo(String codigo, String motivo, String usuario, LocalDateTime fecha) {
    }

    private static final String SELECT = """
            SELECT v.*, uc.nombre_completo AS creado_por_nombre, ua.nombre_completo AS actualizado_por_nombre
            FROM vista_bien v
            LEFT JOIN usuario uc ON uc.id = v.creado_por
            LEFT JOIN usuario ua ON ua.id = v.actualizado_por
            """;

    public BienRepositorio(BaseDatos baseDatos) {
        super(baseDatos);
    }

    private static Bien mapear(ResultSet rs) throws SQLException {
        return new Bien(
                rs.getInt("id"),
                rs.getString("codigo_patrimonial"),
                rs.getString("codigo_anterior"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getInt("categoria_id"),
                rs.getString("categoria_nombre"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getString("serial"),
                rs.getString("color"),
                rs.getString("material"),
                rs.getString("dimensiones"),
                fecha(rs, "fecha_ingreso"),
                decimal(rs, "valor_adquisicion"),
                rs.getString("moneda"),
                FormaAdquisicion.valueOf(rs.getString("forma_adquisicion")),
                rs.getString("numero_documento_adquisicion"),
                rs.getString("proveedor"),
                Titularidad.valueOf(rs.getString("titularidad")),
                EstadoBien.valueOf(rs.getString("estado")),
                CondicionFisica.valueOf(rs.getString("condicion_fisica")),
                enteroNulo(rs, "ubicacion_id"),
                rs.getString("ubicacion_nombre"),
                rs.getString("departamento_nombre"),
                rs.getString("sede_nombre"),
                enteroNulo(rs, "responsable_uso_id"),
                rs.getString("responsable_uso_nombre"),
                enteroNulo(rs, "responsable_admin_id"),
                rs.getString("responsable_admin_nombre"),
                enteroNulo(rs, "responsable_patrimonial_id"),
                rs.getString("responsable_patrimonial_nombre"),
                rs.getString("observaciones"),
                rs.getString("foto_principal"),
                rs.getInt("activo") == 1,
                rs.getString("creado_por_nombre"),
                fechaHora(rs, "creado_en"),
                rs.getString("actualizado_por_nombre"),
                fechaHora(rs, "actualizado_en"));
    }

    public List<Bien> buscar(FiltroBien filtro) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> parametros = new ArrayList<>();
        String texto = filtro.texto() == null ? "" : filtro.texto().trim();
        if (!texto.isEmpty()) {
            sql.append("""
                     AND (v.codigo_patrimonial LIKE ? OR v.nombre LIKE ? OR v.serial LIKE ?
                          OR v.marca LIKE ? OR v.modelo LIKE ? OR v.codigo_anterior LIKE ?)
                    """);
            String patron = "%" + texto + "%";
            for (int i = 0; i < 6; i++) {
                parametros.add(patron);
            }
        }
        if (filtro.categoriaId() != null) {
            sql.append(" AND v.categoria_id = ?");
            parametros.add(filtro.categoriaId());
        }
        if (filtro.estado() != null) {
            sql.append(" AND v.estado = ?");
            parametros.add(filtro.estado());
        }
        if (filtro.ubicacionId() != null) {
            sql.append(" AND v.ubicacion_id = ?");
            parametros.add(filtro.ubicacionId());
        }
        if (!filtro.incluirDesincorporados()) {
            sql.append(" AND v.estado <> 'DESINCORPORADO' AND v.activo = 1");
        }
        sql.append(" ORDER BY v.nombre");
        return consultar(sql.toString(), BienRepositorio::mapear, parametros.toArray());
    }

    public Optional<Bien> buscarPorId(int id) {
        return consultarUno(SELECT + " WHERE v.id = ?", BienRepositorio::mapear, id);
    }

    public Optional<Bien> buscarPorCodigo(String codigo) {
        return consultarUno(SELECT + " WHERE v.codigo_patrimonial = ?", BienRepositorio::mapear, codigo);
    }

    public List<Bien> recientes(int limite) {
        return consultar(SELECT + " WHERE v.activo = 1 ORDER BY v.creado_en DESC, v.id DESC LIMIT ?",
                BienRepositorio::mapear, limite);
    }

    public List<Bien> dePersona(int personaId) {
        return consultar(SELECT + """
                 WHERE v.responsable_uso_id = ? OR v.responsable_admin_id = ? OR v.responsable_patrimonial_id = ?
                 ORDER BY v.nombre
                """, BienRepositorio::mapear, personaId, personaId, personaId);
    }

    public boolean existeCodigo(String codigo, Integer excluirId) {
        return consultarUno("SELECT id FROM bien WHERE codigo_patrimonial = ? AND id <> ?",
                rs -> rs.getInt(1), codigo, excluirId == null ? -1 : excluirId).isPresent();
    }

    public boolean codigoUsado(String codigo) {
        long enBienes = contar("SELECT COUNT(*) FROM bien WHERE codigo_patrimonial = ?", codigo);
        long enHistorial = contar("SELECT COUNT(*) FROM bien_codigo_historial WHERE codigo = ?", codigo);
        return enBienes > 0 || enHistorial > 0;
    }

    public int insertar(Bien b) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, b);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el bien", e);
        }
    }

    public int insertar(Connection c, Bien b) throws SQLException {
        return (int) insertar(c, """
                        INSERT INTO bien (codigo_patrimonial, codigo_anterior, nombre, descripcion, categoria_id,
                                          marca, modelo, serial, color, material, dimensiones, fecha_ingreso,
                                          valor_adquisicion, moneda, forma_adquisicion, numero_documento_adquisicion,
                                          proveedor, titularidad, estado, condicion_fisica, ubicacion_id,
                                          responsable_uso_id, responsable_admin_id, responsable_patrimonial_id,
                                          observaciones, foto_principal, activo, creado_por, creado_en)
                        VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,
                                (SELECT id FROM usuario WHERE usuario = ?), ?)
                        """,
                b.codigoPatrimonial(), b.codigoAnterior(), b.nombre(), b.descripcion(), b.categoriaId(),
                b.marca(), b.modelo(), b.serial(), b.color(), b.material(), b.dimensiones(), b.fechaIngreso(),
                b.valorAdquisicion(), b.moneda(), b.formaAdquisicion(), b.numeroDocumentoAdquisicion(),
                b.proveedor(), b.titularidad(), b.estado(), b.condicionFisica(), b.ubicacionId(),
                b.responsableUsoId(), b.responsableAdminId(), b.responsablePatrimonialId(),
                b.observaciones(), b.fotoPrincipal(), b.activo(), b.creadoPor(), Fechas.texto(LocalDateTime.now()));
    }

    public void actualizar(Bien b, String usuario) {
        try (Connection c = baseDatos.abrir()) {
            actualizar(c, b, usuario);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el bien", e);
        }
    }

    public void actualizar(Connection c, Bien b, String usuario) throws SQLException {
        ejecutar(c, """
                UPDATE bien SET codigo_patrimonial = ?, codigo_anterior = ?, nombre = ?, descripcion = ?,
                       categoria_id = ?, marca = ?, modelo = ?, serial = ?, color = ?, material = ?,
                       dimensiones = ?, fecha_ingreso = ?, valor_adquisicion = ?, moneda = ?,
                       forma_adquisicion = ?, numero_documento_adquisicion = ?, proveedor = ?, titularidad = ?,
                       estado = ?, condicion_fisica = ?, ubicacion_id = ?, responsable_uso_id = ?,
                       responsable_admin_id = ?, responsable_patrimonial_id = ?, observaciones = ?,
                       foto_principal = ?, actualizado_por = (SELECT id FROM usuario WHERE usuario = ?),
                       actualizado_en = ?
                WHERE id = ?
                """,
                b.codigoPatrimonial(), b.codigoAnterior(), b.nombre(), b.descripcion(), b.categoriaId(),
                b.marca(), b.modelo(), b.serial(), b.color(), b.material(), b.dimensiones(), b.fechaIngreso(),
                b.valorAdquisicion(), b.moneda(), b.formaAdquisicion(), b.numeroDocumentoAdquisicion(),
                b.proveedor(), b.titularidad(), b.estado(), b.condicionFisica(), b.ubicacionId(),
                b.responsableUsoId(), b.responsableAdminId(), b.responsablePatrimonialId(), b.observaciones(),
                b.fotoPrincipal(), usuario, Fechas.texto(LocalDateTime.now()), b.id());
    }

    public void cambiarEstado(int bienId, EstadoBien estado, String usuario) {
        try (Connection c = baseDatos.abrir()) {
            cambiarEstado(c, bienId, estado, usuario);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado del bien", e);
        }
    }

    public void cambiarEstado(Connection c, int bienId, EstadoBien estado, String usuario) throws SQLException {
        ejecutar(c, """
                UPDATE bien SET estado = ?, actualizado_por = (SELECT id FROM usuario WHERE usuario = ?),
                       actualizado_en = ? WHERE id = ?
                """, estado, usuario, Fechas.texto(LocalDateTime.now()), bienId);
    }

    public void actualizarCondicion(int bienId, CondicionFisica condicion, String usuario) {
        try (Connection c = baseDatos.abrir()) {
            actualizarCondicion(c, bienId, condicion, usuario);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la condicion del bien", e);
        }
    }

    public void actualizarCondicion(Connection c, int bienId, CondicionFisica condicion, String usuario)
            throws SQLException {
        ejecutar(c, """
                UPDATE bien SET condicion_fisica = ?, actualizado_por = (SELECT id FROM usuario WHERE usuario = ?),
                       actualizado_en = ? WHERE id = ?
                """, condicion, usuario, Fechas.texto(LocalDateTime.now()), bienId);
    }

    public void actualizarUbicacion(int bienId, Integer ubicacionId, String usuario) {
        try (Connection c = baseDatos.abrir()) {
            actualizarUbicacion(c, bienId, ubicacionId, usuario);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la ubicacion del bien", e);
        }
    }

    public void actualizarUbicacion(Connection c, int bienId, Integer ubicacionId, String usuario)
            throws SQLException {
        ejecutar(c, """
                UPDATE bien SET ubicacion_id = ?, actualizado_por = (SELECT id FROM usuario WHERE usuario = ?),
                       actualizado_en = ? WHERE id = ?
                """, ubicacionId, usuario, Fechas.texto(LocalDateTime.now()), bienId);
    }

    public void actualizarResponsable(Connection c, int bienId, com.ven911.sigep.domain.TipoAsignacion tipo,
                                      Integer personaId, String usuario) throws SQLException {
        String columna = switch (tipo) {
            case USO -> "responsable_uso_id";
            case ADMINISTRATIVO -> "responsable_admin_id";
            case PATRIMONIAL -> "responsable_patrimonial_id";
        };
        ejecutar(c, "UPDATE bien SET " + columna + " = ?, actualizado_por ="
                + " (SELECT id FROM usuario WHERE usuario = ?), actualizado_en = ? WHERE id = ?",
                personaId, usuario, Fechas.texto(LocalDateTime.now()), bienId);
    }

    public void actualizarFoto(int bienId, String ruta, String usuario) {
        ejecutar("UPDATE bien SET foto_principal = ?, actualizado_por = (SELECT id FROM usuario WHERE usuario = ?),"
                + " actualizado_en = ? WHERE id = ?", ruta, usuario, Fechas.texto(LocalDateTime.now()), bienId);
    }

    public void registrarCodigoHistorial(int bienId, String codigo, String motivo, int usuarioId) {
        insertar("INSERT INTO bien_codigo_historial (bien_id, codigo, motivo, usuario_id, fecha) VALUES (?,?,?,?,?)",
                bienId, codigo, motivo, usuarioId, Fechas.texto(LocalDateTime.now()));
    }

    public void registrarCodigoHistorial(Connection c, int bienId, String codigo, String motivo, int usuarioId)
            throws SQLException {
        insertar(c, "INSERT INTO bien_codigo_historial (bien_id, codigo, motivo, usuario_id, fecha)"
                + " VALUES (?,?,?,?,?)", bienId, codigo, motivo, usuarioId, Fechas.texto(LocalDateTime.now()));
    }

    public List<CambioCodigo> historialCodigos(int bienId) {
        return consultar("""
                SELECT h.codigo, h.motivo, u.nombre_completo, h.fecha
                FROM bien_codigo_historial h JOIN usuario u ON u.id = h.usuario_id
                WHERE h.bien_id = ? ORDER BY h.fecha DESC
                """, rs -> new CambioCodigo(rs.getString("codigo"), rs.getString("motivo"),
                rs.getString("nombre_completo"), fechaHora(rs, "fecha")), bienId);
    }

    public long contar() {
        return contar("SELECT COUNT(*) FROM bien WHERE activo = 1");
    }

    public long contarPorEstado(EstadoBien estado) {
        return contar("SELECT COUNT(*) FROM bien WHERE estado = ? AND activo = 1", estado);
    }

    public long contarOperativos() {
        return contar("SELECT COUNT(*) FROM bien WHERE activo = 1 AND estado NOT IN ('DESINCORPORADO','EXTRAVIADO')");
    }

    public BigDecimal valorTotal() {
        return consultarUno("SELECT COALESCE(SUM(valor_adquisicion),0) FROM bien WHERE activo = 1 AND estado <> 'DESINCORPORADO'",
                rs -> BigDecimal.valueOf(rs.getDouble(1))).orElse(BigDecimal.ZERO);
    }

    public long contarPorCategoria(int categoriaId) {
        return contar("SELECT COUNT(*) FROM bien WHERE categoria_id = ? AND activo = 1", categoriaId);
    }

    public List<Object[]> resumenPorCategoria() {
        return consultar("""
                SELECT c.nombre, COUNT(b.id), COALESCE(SUM(b.valor_adquisicion),0)
                FROM categoria c LEFT JOIN bien b ON b.categoria_id = c.id AND b.activo = 1
                GROUP BY c.id ORDER BY COUNT(b.id) DESC
                """, rs -> new Object[]{rs.getString(1), rs.getLong(2), rs.getDouble(3)});
    }

    public List<Object[]> resumenPorEstado() {
        return consultar("""
                SELECT estado, COUNT(*) FROM bien WHERE activo = 1 GROUP BY estado ORDER BY COUNT(*) DESC
                """, rs -> new Object[]{rs.getString(1), rs.getLong(2)});
    }

    public void asegurarFotoNula(int bienId) {
        ejecutar("UPDATE bien SET foto_principal = NULL WHERE id = ?", bienId);
    }
}
