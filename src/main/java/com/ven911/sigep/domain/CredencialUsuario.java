package com.ven911.sigep.domain;

/** Credencial persistida de un usuario: hash y salt, nunca la contrasena. */
public record CredencialUsuario(int usuarioId, String hash, String salt) {
}
