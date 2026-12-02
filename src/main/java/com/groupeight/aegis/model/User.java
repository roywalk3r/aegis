package com.groupeight.aegis.model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class User {
    private static final String HASH_SCHEME = "pbkdf2-sha256";
    private static final int HASH_ITERATIONS = 600_000;

    public static boolean registerUser(String username, String firstName, String lastName, String password)
    throws SQLException, GeneralSecurityException {
        String sql = """
                INSERT INTO public.users (username, first_name, last_name, password_hash, updated_at)
                VALUES (?, ?, ?, ?, now())
                ON CONFLICT (username) DO NOTHING
                """;
        String passwordHash = hashPassword(password);

        try(var connection = Database.connect();
            var statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, firstName);
            statement.setString(3, lastName);
            statement.setString(4, passwordHash);
            return statement.executeUpdate() == 1;
        }
    }

    public static boolean authenticate(String username, String password)
            throws SQLException, GeneralSecurityException {
        String sql = """
                SELECT password_hash FROM public.users
                WHERE username = ? AND deleted_at IS NULL
                """;
        String storedHash;
        try (var connection = Database.connect();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (var result = statement.executeQuery()) {
                storedHash = result.next() ? result.getString("password_hash") : null;
            }
        }
        return storedHash != null && passwordMatches(password, storedHash);
    }

    private static String hashPassword(String password) throws GeneralSecurityException {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        var base64 = Base64.getEncoder();
        return HASH_SCHEME + "$" + HASH_ITERATIONS + "$"
                + base64.encodeToString(salt) + "$"
                + base64.encodeToString(deriveHash(password, salt, HASH_ITERATIONS));
    }

    private static boolean passwordMatches(String password, String storedHash)
            throws GeneralSecurityException {
        String[] parts = storedHash.split("\\$", -1);
        if (parts.length != 4 || !HASH_SCHEME.equals(parts[0])) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);
            var base64 = Base64.getDecoder();
            byte[] salt = base64.decode(parts[2]);
            byte[] expected = base64.decode(parts[3]);
            if (iterations != HASH_ITERATIONS || salt.length != 16 || expected.length != 32) {
                return false;
            }
            return MessageDigest.isEqual(expected, deriveHash(password, salt, iterations));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] deriveHash(String password, byte[] salt, int iterations)
            throws GeneralSecurityException {
        var spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try {
            var factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
