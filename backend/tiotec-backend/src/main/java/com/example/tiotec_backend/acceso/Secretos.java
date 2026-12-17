package com.example.tiotec_backend.acceso;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

final class Secretos {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of();

    private Secretos() {}

    static String aleatorio(int longitud) {
        byte[] bytes = new byte[longitud];
        RANDOM.nextBytes(bytes);
        return HEX.formatHex(bytes);
    }

    static String clave(String valor) {
        String sal = aleatorio(16);
        return sal + ":" + HEX.formatHex(derivar(valor, sal));
    }

    static boolean coincide(String valor, String hash) {
        String[] datos = hash.split(":", 2);
        return MessageDigest.isEqual(derivar(valor, datos[0]), HEX.parseHex(datos[1]));
    }

    private static byte[] derivar(String valor, String sal) {
        PBEKeySpec especificacion = new PBEKeySpec(valor.toCharArray(), HEX.parseHex(sal), 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("PBKDF2 no está disponible.", error);
        } finally {
            especificacion.clearPassword();
        }
    }
}
