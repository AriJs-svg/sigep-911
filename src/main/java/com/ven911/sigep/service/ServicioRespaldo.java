package com.ven911.sigep.service;

import com.ven911.sigep.config.AppConfig;
import com.ven911.sigep.config.BaseDatos;
import com.ven911.sigep.exception.PersistenciaException;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Archivos;
import com.ven911.sigep.util.Fechas;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public final class ServicioRespaldo extends ServicioBase {

    private static final DateTimeFormatter SELLO = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final AppConfig config;
    private final BaseDatos baseDatos;

    public ServicioRespaldo(AppConfig config, BaseDatos baseDatos, ServicioAuditoria auditoria) {
        super(auditoria);
        this.config = config;
        this.baseDatos = baseDatos;
    }

    public Path crear() {
        exigir(Permiso.RESPALDOS_GESTIONAR);
        try {
            Files.createDirectories(config.respaldosDir());
            Path destino = config.respaldosDir()
                    .resolve("SIGEP-911-respaldo-" + LocalDateTime.now().format(SELLO) + ".zip");
            escribirRespaldo(destino);
            auditar("CREAR_RESPALDO", "respaldo", null, destino.getFileName().toString());
            return destino;
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo crear el respaldo", e);
        }
    }

    public List<Path> listar() {
        exigir(Permiso.RESPALDOS_GESTIONAR);
        try (var flujo = Files.list(config.respaldosDir())) {
            return flujo.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".zip"))
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .toList();
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo consultar la carpeta de respaldos", e);
        }
    }

    public void restaurar(Path respaldo) {
        exigir(Permiso.RESPALDOS_GESTIONAR);
        if (respaldo == null || !Files.isRegularFile(respaldo)) {
            throw new ValidacionException("Debe seleccionar un archivo de respaldo valido");
        }
        Path temporal = null;
        try {
            temporal = Files.createTempDirectory("sigep-restauracion-");
            descomprimir(respaldo, temporal);
            Path dbRespaldo = temporal.resolve("datos").resolve(baseDatos.archivo().getFileName().toString());
            if (!Files.isRegularFile(dbRespaldo)) {
                throw new ValidacionException("El respaldo no contiene la base de datos esperada");
            }
            validarBaseDatos(dbRespaldo);
            crearCopiaDeSeguridad();
            Files.copy(dbRespaldo, baseDatos.archivo(), StandardCopyOption.REPLACE_EXISTING);
            Path documentos = temporal.resolve("documentos");
            if (Files.isDirectory(documentos)) {
                borrarArbol(config.documentosDir());
                Files.createDirectories(config.documentosDir());
                Archivos.copiarArbol(documentos, config.documentosDir());
            }
            auditar("RESTAURAR_RESPALDO", "respaldo", null, respaldo.getFileName().toString());
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo restaurar el respaldo", e);
        } finally {
            if (temporal != null) {
                borrarArbol(temporal);
            }
        }
    }

    private void escribirRespaldo(Path destino) throws IOException {
        try (OutputStream salida = Files.newOutputStream(destino);
             ZipOutputStream zip = new ZipOutputStream(salida)) {
            agregarArchivo(zip, baseDatos.archivo(), "datos/" + baseDatos.archivo().getFileName());
            agregarArbol(zip, config.documentosDir(), "documentos");
            String manifiesto = "SIGEP-911 · Respaldo generado el " + Fechas.visual(LocalDateTime.now())
                    + "\nUsuario: " + usuarioActual().usuario() + " (" + usuarioActual().rol().name() + ")"
                    + "\nBase de datos: " + baseDatos.archivo().getFileName()
                    + "\nFormato: 1\n";
            zip.putNextEntry(new ZipEntry("manifiesto.txt"));
            zip.write(manifiesto.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
    }

    private Path crearCopiaDeSeguridad() throws IOException {
        Path copia = config.respaldosDir()
                .resolve("SIGEP-911-pre-restauracion-" + LocalDateTime.now().format(SELLO) + ".zip");
        escribirRespaldo(copia);
        return copia;
    }

    private static void agregarArbol(ZipOutputStream zip, Path raiz, String prefijo) throws IOException {
        if (!Files.isDirectory(raiz)) {
            return;
        }
        try (var flujo = Files.walk(raiz)) {
            for (Path ruta : flujo.filter(Files::isRegularFile).toList()) {
                String relativa = raiz.relativize(ruta).toString().replace('\\', '/');
                agregarArchivo(zip, ruta, prefijo + "/" + relativa);
            }
        }
    }

    private static void agregarArchivo(ZipOutputStream zip, Path archivo, String nombre) throws IOException {
        if (!Files.isRegularFile(archivo)) {
            return;
        }
        zip.putNextEntry(new ZipEntry(nombre));
        Files.copy(archivo, zip);
        zip.closeEntry();
    }

    private static void descomprimir(Path zip, Path destino) throws IOException {
        try (ZipInputStream entrada = new ZipInputStream(Files.newInputStream(zip))) {
            ZipEntry entradaZip;
            while ((entradaZip = entrada.getNextEntry()) != null) {
                Path objetivo = destino.resolve(entradaZip.getName()).normalize();
                if (!objetivo.startsWith(destino)) {
                    throw new ValidacionException("El respaldo contiene rutas no permitidas");
                }
                if (entradaZip.isDirectory()) {
                    Files.createDirectories(objetivo);
                    continue;
                }
                Files.createDirectories(objetivo.getParent());
                Files.copy(entrada, objetivo, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private static void validarBaseDatos(Path archivo) {
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + archivo);
             Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("PRAGMA integrity_check")) {
                if (!rs.next() || !"ok".equalsIgnoreCase(rs.getString(1))) {
                    throw new ValidacionException("El archivo de base de datos del respaldo esta danado");
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM sqlite_master WHERE type='table'"
                    + " AND name IN ('usuario','bien','asignacion','movimiento','auditoria')")) {
                if (!rs.next() || rs.getInt(1) < 5) {
                    throw new ValidacionException("El respaldo no corresponde a una base de datos de SIGEP-911");
                }
            }
        } catch (java.sql.SQLException e) {
            throw new ValidacionException("No se pudo validar la base de datos del respaldo: " + e.getMessage());
        }
    }

    private static void borrarArbol(Path raiz) {
        if (raiz == null || !Files.exists(raiz)) {
            return;
        }
        try (var flujo = Files.walk(raiz)) {
            flujo.sorted(Comparator.reverseOrder()).forEach(ruta -> {
                try {
                    Files.deleteIfExists(ruta);
                } catch (IOException ignored) {
                    // Un archivo bloqueado se omite; el respaldo ya fue validado.
                }
            });
        } catch (IOException ignored) {
            // La limpieza es best-effort.
        }
    }
}
