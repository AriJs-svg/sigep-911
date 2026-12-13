package com.ven911.sigep.config;

import com.ven911.sigep.exception.PersistenciaException;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Fabrica de conexiones JDBC hacia SQLite. Cada conexion activa las claves
 * foraneas y un tiempo de espera para escrituras concurrentes.
 */
public final class BaseDatos {

    private final Path archivo;

    public BaseDatos(Path archivo) {
        this.archivo = Objects.requireNonNull(archivo, "archivo");
    }

    public Path archivo() {
        return archivo;
    }

    public Connection abrir() {
        try {
            Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + archivo);
            try (var st = conexion.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
                st.execute("PRAGMA busy_timeout = 5000");
            }
            return conexion;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo abrir la base de datos: " + archivo, e);
        }
    }

    public <T> T enTransaccion(TrabajoTransaccional<T> trabajo) {
        try (Connection conexion = abrir()) {
            boolean autoCommit = conexion.getAutoCommit();
            conexion.setAutoCommit(false);
            try {
                T resultado = trabajo.ejecutar(conexion);
                conexion.commit();
                return resultado;
            } catch (RuntimeException | SQLException e) {
                conexion.rollback();
                if (e instanceof SQLException sql) {
                    throw new PersistenciaException("Error de base de datos: " + sql.getMessage(), sql);
                }
                throw (RuntimeException) e;
            } finally {
                conexion.setAutoCommit(autoCommit);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexion a la base de datos", e);
        }
    }

    public void ejecutar(String sql) {
        try (Connection conexion = abrir(); var st = conexion.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new PersistenciaException("Error ejecutando SQL: " + sql, e);
        }
    }

    @FunctionalInterface
    public interface TrabajoTransaccional<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }
}
