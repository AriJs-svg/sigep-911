package com.ven911.sigep.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Configuracion de arranque de la aplicacion: rutas de trabajo y version.
 * La carpeta base se puede redefinir con -Dsigep.home=/ruta.
 */
public final class AppConfig {

    private final Path baseDir;
    private final Properties propiedades;

    private AppConfig(Path baseDir) {
        this.baseDir = baseDir;
        this.propiedades = cargarPropiedades();
    }

    public static AppConfig crear() {
        String home = System.getProperty("sigep.home", System.getProperty("user.dir"));
        return new AppConfig(Paths.get(home).toAbsolutePath().normalize());
    }

    private static Properties cargarPropiedades() {
        Properties p = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream("/app.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer app.properties", e);
        }
        return p;
    }

    public Path baseDir() {
        return baseDir;
    }

    public String version() {
        return propiedades.getProperty("app.version", "1.0.0");
    }

    public String nombreApp() {
        return propiedades.getProperty("app.nombre", "SIGEP-911");
    }

    public Path dbPath() {
        String override = System.getProperty("sigep.db");
        if (override != null && !override.isBlank()) {
            return Paths.get(override).toAbsolutePath().normalize();
        }
        return baseDir.resolve("datos").resolve("sigep911.db");
    }

    public Path documentosDir() {
        return baseDir.resolve("datos").resolve("documentos");
    }

    public Path respaldosDir() {
        return baseDir.resolve("datos").resolve("respaldos");
    }

    public Path reportesDir() {
        return baseDir.resolve("datos").resolve("reportes");
    }

    public void prepararCarpetas() throws IOException {
        Files.createDirectories(dbPath().getParent());
        Files.createDirectories(documentosDir());
        Files.createDirectories(respaldosDir());
        Files.createDirectories(reportesDir());
    }
}
