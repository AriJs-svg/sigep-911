package com.ven911.sigep.security;

/** Guarda la sesion vigente. La aplicacion de escritorio atiende un solo usuario a la vez. */
public final class SesionActual {

    private static volatile Sesion sesion;

    private SesionActual() {
    }

    public static Sesion actual() {
        return sesion;
    }

    public static void iniciar(Sesion nueva) {
        sesion = nueva;
    }

    public static void cerrar() {
        sesion = null;
    }

    public static boolean haySesion() {
        return sesion != null;
    }

    public static void exigir(Permiso permiso) {
        Sesion.requerida().exigir(permiso);
    }
}
