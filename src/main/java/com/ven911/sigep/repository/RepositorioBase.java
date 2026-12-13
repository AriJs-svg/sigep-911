package com.ven911.sigep.repository;

import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.util.Fechas;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Utilidades JDBC compartidas por los repositorios. */
public abstract class RepositorioBase {

    protected final BaseDatos baseDatos;

    protected RepositorioBase(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    @FunctionalInterface
    public interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    protected <T> List<T> consultar(String sql, Mapeador<T> mapeador, Object... parametros) {
        try (Connection c = baseDatos.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            enlazar(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> filas = new ArrayList<>();
                while (rs.next()) {
                    filas.add(mapeador.mapear(rs));
                }
                return filas;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error consultando datos: " + e.getMessage(), e);
        }
    }

    protected <T> Optional<T> consultarUno(String sql, Mapeador<T> mapeador, Object... parametros) {
        List<T> filas = consultar(sql, mapeador, parametros);
        return filas.isEmpty() ? Optional.empty() : Optional.ofNullable(filas.get(0));
    }

    protected long contar(String sql, Object... parametros) {
        try (Connection c = baseDatos.abrir()) {
            return contar(c, sql, parametros);
        } catch (SQLException e) {
            throw new PersistenciaException("Error contando registros: " + e.getMessage(), e);
        }
    }

    protected long contar(Connection c, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            enlazar(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    protected int ejecutar(String sql, Object... parametros) {
        try (Connection c = baseDatos.abrir()) {
            return ejecutar(c, sql, parametros);
        } catch (SQLException e) {
            throw new PersistenciaException("Error ejecutando la operacion: " + e.getMessage(), e);
        }
    }

    protected int ejecutar(Connection c, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            enlazar(ps, parametros);
            return ps.executeUpdate();
        }
    }

    protected long insertar(String sql, Object... parametros) {
        try (Connection c = baseDatos.abrir()) {
            return insertar(c, sql, parametros);
        } catch (SQLException e) {
            throw new PersistenciaException("Error insertando el registro: " + e.getMessage(), e);
        }
    }

    protected long insertar(Connection c, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            enlazar(ps, parametros);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                return claves.next() ? claves.getLong(1) : 0;
            }
        }
    }

    protected static void enlazar(PreparedStatement ps, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            Object valor = parametros[i];
            int indice = i + 1;
            if (valor == null) {
                ps.setNull(indice, Types.NULL);
            } else if (valor instanceof String s) {
                ps.setString(indice, s);
            } else if (valor instanceof Integer n) {
                ps.setInt(indice, n);
            } else if (valor instanceof Long n) {
                ps.setLong(indice, n);
            } else if (valor instanceof Boolean b) {
                ps.setInt(indice, b ? 1 : 0);
            } else if (valor instanceof BigDecimal d) {
                ps.setDouble(indice, d.doubleValue());
            } else if (valor instanceof Double d) {
                ps.setDouble(indice, d);
            } else if (valor instanceof LocalDate fecha) {
                ps.setString(indice, Fechas.texto(fecha));
            } else if (valor instanceof LocalDateTime fechaHora) {
                ps.setString(indice, Fechas.texto(fechaHora));
            } else if (valor instanceof Enum<?> e) {
                ps.setString(indice, e.name());
            } else {
                ps.setObject(indice, valor);
            }
        }
    }

    protected static String texto(ResultSet rs, String columna) throws SQLException {
        return rs.getString(columna);
    }

    protected static LocalDate fecha(ResultSet rs, String columna) throws SQLException {
        return Fechas.aFecha(rs.getString(columna));
    }

    protected static LocalDateTime fechaHora(ResultSet rs, String columna) throws SQLException {
        return Fechas.aFechaHora(rs.getString(columna));
    }

    protected static BigDecimal decimal(ResultSet rs, String columna) throws SQLException {
        double valor = rs.getDouble(columna);
        return rs.wasNull() ? BigDecimal.ZERO : BigDecimal.valueOf(valor);
    }

    protected static Integer enteroNulo(ResultSet rs, String columna) throws SQLException {
        int valor = rs.getInt(columna);
        return rs.wasNull() ? null : valor;
    }

    protected static <E extends Enum<E>> E enumerado(ResultSet rs, String columna, Class<E> tipo)
            throws SQLException {
        String valor = rs.getString(columna);
        return valor == null ? null : Enum.valueOf(tipo, valor);
    }
}
