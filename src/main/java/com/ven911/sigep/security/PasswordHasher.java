package com.ven911.sigep.security;

import com.ven911.sigep.exception.ValidacionException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Hash de contrasenas con PBKDF2-HMAC-SHA256, salt aleatorio por usuario y
 * comparacion en tiempo constante. Nunca se almacena la contrasena en claro.
 */
public final class PasswordHasher {

    public static final int ITERACIONES = 210_000;
    private static final int LONGITUD_CLAVE = 256;
    private static final int LONGITUD_SALT = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    public record Hash(String hash, String salt) {
    }

    public Hash hashear(String password) {
        byte[] salt = new byte[LONGITUD_SALT];
        RANDOM.nextBytes(salt);
        byte[] derivada = derivar(password, salt, ITERACIONES);
        return new Hash(Base64.getEncoder().encodeToString(derivada),
                Base64.getEncoder().encodeToString(salt));
    }

    public boolean verificar(String password, String hash, String salt) {
        if (password == null || hash == null || salt == null) {
            return false;
        }
        try {
            byte[] saltBytes = Base64.getDecoder().decode(salt);
            byte[] esperado = Base64.getDecoder().decode(hash);
            byte[] calculado = derivar(password, saltBytes, ITERACIONES);
            return java.security.MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Consume tiempo de CPU similar cuando el usuario no existe. */
    public void verificarSenuelo(String password) {
        derivar(password == null ? "" : password, new byte[LONGITUD_SALT], ITERACIONES);
    }

    private static byte[] derivar(String password, byte[] salt, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iteraciones, LONGITUD_CLAVE);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("No se pudo derivar la clave", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** Politica minima de contrasenas institucionales. */
    public static void validarFortaleza(String password) {
        if (password == null || password.length() < 10) {
            throw new ValidacionException("La contrasena debe tener al menos 10 caracteres");
        }
        boolean mayuscula = password.chars().anyMatch(Character::isUpperCase);
        boolean minuscula = password.chars().anyMatch(Character::isLowerCase);
        boolean digito = password.chars().anyMatch(Character::isDigit);
        boolean simbolo = password.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
        if (!mayuscula || !minuscula || !digito || !simbolo) {
            throw new ValidacionException(
                    "La contrasena debe incluir mayusculas, minusculas, numeros y un simbolo");
        }
    }
}
