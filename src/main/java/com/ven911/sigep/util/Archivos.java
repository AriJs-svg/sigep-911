package com.ven911.sigep.util;

import com.ven911.sigep.exception.PersistenciaException;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Almacena los archivos adjuntos fuera de SQLite. En la base solo se guarda la
 * ruta relativa a la carpeta de documentos.
 */
public final class Archivos {

    private static final DateTimeFormatter SELLO = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS");

    private Archivos() {
    }

    public record Guardado(String rutaRelativa, String mime, long tamano) {
    }

    public static Guardado guardar(Path origen, Path raizDocumentos, String subcarpeta) {
        if (origen == null || !Files.isRegularFile(origen)) {
            throw new PersistenciaException("El archivo seleccionado no existe");
        }
        try {
            Path destinoDir = raizDocumentos.resolve(subcarpeta).normalize();
            asegurarDentro(raizDocumentos, destinoDir);
            Files.createDirectories(destinoDir);
            String nombre = LocalDateTime.now().format(SELLO) + "-" + Texto.archivoSeguro(origen.getFileName().toString());
            Path destino = destinoDir.resolve(nombre);
            Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);
            String mime = Files.probeContentType(destino);
            return new Guardado(raizDocumentos.relativize(destino).toString().replace('\\', '/'),
                    mime == null ? "application/octet-stream" : mime,
                    Files.size(destino));
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo copiar el archivo adjunto", e);
        }
    }

    public static Path resolver(Path raizDocumentos, String rutaRelativa) {
        if (rutaRelativa == null || rutaRelativa.isBlank()) {
            return null;
        }
        Path destino = raizDocumentos.resolve(rutaRelativa).normalize();
        asegurarDentro(raizDocumentos, destino);
        return destino;
    }

    public static boolean abrir(Path archivo) {
        if (archivo == null || !Files.exists(archivo)) {
            return false;
        }
        if (!Desktop.isDesktopSupported()) {
            return false;
        }
        try {
            Desktop.getDesktop().open(archivo.toFile());
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static void copiarArbol(Path origen, Path destino) throws IOException {
        if (!Files.exists(origen)) {
            return;
        }
        try (var flujo = Files.walk(origen)) {
            for (Path ruta : flujo.toList()) {
                Path relativa = origen.relativize(ruta);
                Path objetivo = destino.resolve(relativa);
                if (Files.isDirectory(ruta)) {
                    Files.createDirectories(objetivo);
                } else {
                    Files.createDirectories(objetivo.getParent());
                    Files.copy(ruta, objetivo, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void asegurarDentro(Path raiz, Path destino) {
        if (!destino.startsWith(raiz.normalize())) {
            throw new PersistenciaException("Ruta de archivo fuera de la carpeta permitida");
        }
    }
}
