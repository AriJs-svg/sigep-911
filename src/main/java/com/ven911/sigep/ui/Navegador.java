package com.ven911.sigep.ui;

import com.ven911.sigep.config.ContextoApp;

/** Contrato de navegacion que reciben las paginas. */
public interface Navegador {

    void mostrar(String clave);

    void volver();

    void recargar();

    void abrirFicha(int bienId);

    ContextoApp contexto();
}
