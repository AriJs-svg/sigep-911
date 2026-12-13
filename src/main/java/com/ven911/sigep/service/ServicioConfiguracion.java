package com.ven911.sigep.service;

import com.ven911.sigep.domain.ItemConfiguracion;
import com.ven911.sigep.exception.ValidacionException;
import com.ven911.sigep.repository.ConfiguracionRepositorio;
import com.ven911.sigep.security.Permiso;
import com.ven911.sigep.util.Texto;

import java.util.List;
import java.util.Set;

public final class ServicioConfiguracion extends ServicioBase {

    private static final Set<String> CLAVES_EDITABLES = Set.of(
            "institucion.nombre", "institucion.rif", "patrimonio.prefijo",
            "seguridad.max_intentos", "seguridad.minutos_bloqueo",
            "inspeccion.dias_alerta", "mantenimiento.dias_alerta");

    private final ConfiguracionRepositorio repositorio;

    public ServicioConfiguracion(ConfiguracionRepositorio repositorio, ServicioAuditoria auditoria) {
        super(auditoria);
        this.repositorio = repositorio;
    }

    public List<ItemConfiguracion> listar() {
        exigir(Permiso.CONFIGURACION_VER);
        return repositorio.listar();
    }

    public List<ItemConfiguracion> listarEditables() {
        exigir(Permiso.CONFIGURACION_ADMINISTRAR);
        return repositorio.listar().stream().filter(i -> CLAVES_EDITABLES.contains(i.clave())).toList();
    }

    public String valor(String clave, String porDefecto) {
        return repositorio.valor(clave, porDefecto);
    }

    public int entero(String clave, int porDefecto) {
        return repositorio.entero(clave, porDefecto);
    }

    public boolean esEditable(String clave) {
        return CLAVES_EDITABLES.contains(clave);
    }

    public void guardar(String clave, String valor) {
        exigir(Permiso.CONFIGURACION_ADMINISTRAR);
        if (!CLAVES_EDITABLES.contains(clave)) {
            throw new ValidacionException("La clave " + clave + " no es editable desde la aplicacion");
        }
        String limpio = Texto.limpiar(valor);
        if ("patrimonio.prefijo".equals(clave) && !limpio.matches("\\d{1,3}")) {
            throw new ValidacionException("El prefijo patrimonial debe tener entre 1 y 3 digitos");
        }
        if (clave.startsWith("seguridad.") && !limpio.matches("\\d{1,4}")) {
            throw new ValidacionException("El valor de " + clave + " debe ser numerico");
        }
        repositorio.guardar(clave, limpio == null ? "" : limpio, usuarioActual().id());
        auditar("ACTUALIZAR_CONFIGURACION", "configuracion", null, clave + " = " + limpio);
    }

    public String nombreInstitucion() {
        return valor("institucion.nombre", "Coordinacion Regional de Bienes - VEN 9-1-1 Lara");
    }
}
