package com.ven911.sigep.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.ven911.sigep.config.AppConfig;
import com.ven911.sigep.domain.Bien;
import com.ven911.sigep.domain.Documento;
import com.ven911.sigep.domain.Expediente;
import com.ven911.sigep.domain.TipoDocumento;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.BienRepositorio;
import com.ven911.sigep.repository.DocumentoRepositorio;
import com.ven911.sigep.repository.ExpedienteRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Archivos;
import com.ven911.sigep.util.Texto;

public final class ServicioDocumentos extends ServicioBase {

    private final DocumentoRepositorio documentos;
    private final BienRepositorio bienes;
    private final ExpedienteRepositorio expedientes;
    private final AppConfig config;
    private final ServicioConfiguracion configuracion;

    public ServicioDocumentos(DocumentoRepositorio documentos, BienRepositorio bienes,
                              ExpedienteRepositorio expedientes, AppConfig config,
                              ServicioConfiguracion configuracion, ServicioAuditoria auditoria) {
        super(auditoria);
        this.documentos = documentos;
        this.bienes = bienes;
        this.expedientes = expedientes;
        this.config = config;
        this.configuracion = configuracion;
    }

    public List<Documento> porBien(int bienId) {
        exigir(Permiso.DOCUMENTOS_GESTIONAR);
        return documentos.porBien(bienId);
    }

    public List<Documento> porExpediente(int expedienteId) {
        exigir(Permiso.DOCUMENTOS_GESTIONAR);
        return documentos.porExpediente(expedienteId);
    }

    public List<Documento> listar(String texto, TipoDocumento tipo) {
        exigir(Permiso.DOCUMENTOS_GESTIONAR);
        return documentos.listar(texto, tipo);
    }

    public int adjuntar(Path origen, Integer bienId, Integer expedienteId, TipoDocumento tipo,
                        String descripcion) {
        exigir(Permiso.DOCUMENTOS_GESTIONAR);
        if (tipo == null) {
            throw new ValidacionException("tipo", "Debe seleccionar el tipo de documento");
        }
        if (bienId == null && expedienteId == null) {
            throw new ValidacionException("Debe indicar el bien o el expediente al que pertenece el documento");
        }
        String subcarpeta;
        String referencia;
        if (bienId != null) {
            Bien bien = bienes.buscarPorId(bienId)
                    .orElseThrow(() -> new ValidacionException("No existe el bien indicado"));
            subcarpeta = "bienes/" + bien.codigoPatrimonial();
            referencia = bien.codigoPatrimonial();
        } else {
            Expediente e = expedientes.buscarPorId(expedienteId)
                    .orElseThrow(() -> new ValidacionException("No existe el expediente indicado"));
            subcarpeta = "expedientes/" + e.codigo();
            referencia = e.codigo();
        }
        validarTamano(origen);
        Archivos.Guardado guardado = Archivos.guardar(origen, config.documentosDir(), subcarpeta);
        int id = documentos.insertar(bienId, expedienteId, null, origen.getFileName().toString(), tipo,
                guardado.rutaRelativa(), guardado.mime(), guardado.tamano(), Texto.limpiar(descripcion),
                usuarioActual().id());
        auditar("ADJUNTAR_DOCUMENTO", "documento", id,
                tipo.etiqueta() + " · " + referencia + " · " + origen.getFileName());
        return id;
    }

    public void adjuntarFotoPrincipal(int bienId, Path origen) {
        exigir(Permiso.BIENES_EDITAR);
        Bien bien = bienes.buscarPorId(bienId)
                .orElseThrow(() -> new ValidacionException("No existe el bien indicado"));
        validarTamano(origen);
        Archivos.Guardado guardado = Archivos.guardar(origen, config.documentosDir(),
                "bienes/" + bien.codigoPatrimonial());
        documentos.insertar(bienId, null, null, origen.getFileName().toString(), TipoDocumento.FOTO,
                guardado.rutaRelativa(), guardado.mime(), guardado.tamano(), "Fotografia principal",
                usuarioActual().id());
        bienes.actualizarFoto(bienId, guardado.rutaRelativa(), usuarioActual().usuario());
        auditar("ACTUALIZAR_FOTO", "bien", bienId, bien.codigoPatrimonial() + " · " + origen.getFileName());
    }

    public void eliminar(int id) {
        exigir(Permiso.DOCUMENTOS_ELIMINAR);
        Documento documento = documentos.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el documento indicado"));
                        if (documentos.esSoporteProtegido(id)) {
            auditar("ELIMINAR_DOCUMENTO_DENEGADO", "documento", id, documento.nombre());
            throw new ValidacionException("No se puede eliminar este documento: es soporte de una "
                    + "desincorporación o de un expediente cerrado y debe conservarse en el historial");
        }
        if (documento.bienId() != null) {
            bienes.buscarPorId(documento.bienId())
                    .filter(b -> documento.ruta().equals(b.fotoPrincipal()))
                    .ifPresent(b -> bienes.asegurarFotoNula(b.id()));
        }
        Path archivo = Archivos.resolver(config.documentosDir(), documento.ruta());
        try {
            if (archivo != null) {
                Files.deleteIfExists(archivo);
            }
        } catch (Exception e) {
            throw new ValidacionException("No se pudo eliminar el archivo adjunto: " + e.getMessage());
        }
        documentos.eliminar(id);
        auditar("ELIMINAR_DOCUMENTO", "documento", id, documento.nombre());
    }

    public Path rutaAbsoluta(Documento documento) {
        return Archivos.resolver(config.documentosDir(), documento.ruta());
    }

    public boolean abrir(Documento documento) {
        exigir(Permiso.DOCUMENTOS_GESTIONAR);
        return Archivos.abrir(rutaAbsoluta(documento));
    }

    public Path fotoPrincipal(Bien bien) {
        return Archivos.resolver(config.documentosDir(), bien.fotoPrincipal());
    }

    private void validarTamano(Path origen) {
        if (origen == null || !Files.isRegularFile(origen)) {
            throw new ValidacionException("Debe seleccionar un archivo valido");
        }
        int maxMb = configuracion.entero("documentos.max_mb", 25);
        try {
            if (Files.size(origen) > maxMb * 1024L * 1024L) {
                throw new ValidacionException("El archivo supera el limite de " + maxMb + " MB");
            }
        } catch (java.io.IOException e) {
            throw new ValidacionException("No se pudo leer el archivo seleccionado");
        }
    }
}
