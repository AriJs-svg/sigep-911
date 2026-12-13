package com.ven911.sigep.config;

import com.ven911.sigep.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Aplica las migraciones versionadas del esquema. Cada migracion se ejecuta
 * una sola vez dentro de una transaccion y queda registrada en esquema_version.
 */
public final class Migrador {

    public record Migracion(int version, String descripcion, String recurso) {
    }

    private static final List<Migracion> MIGRACIONES = List.of(
            new Migracion(1, "Esquema inicial", "/db/migration/V1__esquema_inicial.sql"),
            new Migracion(2, "Catalogos y configuracion inicial", "/db/migration/V2__catalogos_iniciales.sql")
    );

    private final BaseDatos baseDatos;

    public Migrador(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    public int versionActual() {
        try (Connection c = baseDatos.abrir()) {
            if (!existeTablaVersion(c)) {
                return 0;
            }
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(version),0) FROM esquema_version")) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer la version del esquema", e);
        }
    }

    public List<Migracion> pendientes() {
        int actual = versionActual();
        return MIGRACIONES.stream().filter(m -> m.version() > actual).toList();
    }

    /** Aplica todas las migraciones pendientes y devuelve las versiones aplicadas. */
    public List<Integer> migrar() {
        List<Integer> aplicadas = new ArrayList<>();
        for (Migracion migracion : pendientes()) {
            aplicar(migracion);
            aplicadas.add(migracion.version());
        }
        return aplicadas;
    }

    private void aplicar(Migracion migracion) {
        String script = leer(migracion.recurso());
        baseDatos.enTransaccion(conexion -> {
            asegurarTablaVersion(conexion);
            for (String sentencia : dividirSentencias(script)) {
                try (Statement st = conexion.createStatement()) {
                    st.execute(sentencia);
                }
            }
            try (var ps = conexion.prepareStatement(
                    "INSERT INTO esquema_version(version, descripcion, aplicado_en) VALUES (?,?,datetime('now','localtime'))")) {
                ps.setInt(1, migracion.version());
                ps.setString(2, migracion.descripcion());
                ps.executeUpdate();
            }
            return null;
        });
    }

    private static boolean existeTablaVersion(Connection c) throws SQLException {
        try (var ps = c.prepareStatement(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='esquema_version'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    private static void asegurarTablaVersion(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS esquema_version (
                        version     INTEGER PRIMARY KEY,
                        descripcion TEXT NOT NULL,
                        aplicado_en TEXT NOT NULL
                    )
                    """);
        }
    }

    private static String leer(String recurso) {
        try (InputStream in = Migrador.class.getResourceAsStream(recurso)) {
            if (in == null) {
                throw new PersistenciaException("No se encontro el recurso de migracion " + recurso);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer la migracion " + recurso, e);
        }
    }

    static List<String> dividirSentencias(String script) {
        StringBuilder limpio = new StringBuilder();
        for (String linea : script.split("\\R")) {
            String sinComentario = linea;
            int comentario = linea.indexOf("--");
            if (comentario >= 0) {
                sinComentario = linea.substring(0, comentario);
            }
            if (!sinComentario.isBlank()) {
                limpio.append(sinComentario).append('\n');
            }
        }
        List<String> sentencias = new ArrayList<>();
        for (String parte : limpio.toString().split(";")) {
            if (!parte.isBlank()) {
                sentencias.add(parte.trim());
            }
        }
        return sentencias;
    }
}
