package com.example.kosku.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Passwords are never stored as plain text in the database; they are hashed with SHA-256.
 * On login, the typed password is hashed again and compared.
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
            // SHA-256 is always available on Android, so this never happens.
            throw new IllegalStateException(e);
        }
    }
}
