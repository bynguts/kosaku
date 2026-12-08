package com.example.kosku.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Password tidak disimpan apa adanya di database, tapi di-hash dengan SHA-256.
 * Saat login, password yang diketik di-hash lagi lalu dibandingkan.
 */
public final class PasswordUtils {

    private PasswordUtils() { }

    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 selalu tersedia di Android, jadi ini tidak akan terjadi.
            throw new IllegalStateException(e);
        }
    }
}
