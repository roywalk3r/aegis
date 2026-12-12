package com.groupeight.aegis.model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class User {
    public static final int MIN_PASSWORD_LENGTH = 15;
    private static final String HASH_SCHEME = "pbkdf2-sha256";
    private static final int HASH_ITERATIONS = 600_000;

    public record Account(String username, String firstName, String lastName, Instant createdAt) {}

    public static boolean registerUser(String username, String firstName, String lastName, String password)
    throws SQLException, GeneralSecurityException {
        if (password == null || password.isBlank() || !hasMinimumPasswordLength(password)) {
            throw new IllegalArgumentException("Choose a password with at least " + MIN_PASSWORD_LENGTH
                    + " characters that is not all whitespace.");
        }
        String sql = """
                INSERT INTO users (username, first_name, last_name, password_hash, updated_at)
                VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)
                """;
        String passwordHash = hashPassword(password);

        try(var connection = Database.connect();
            var statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, firstName);
            statement.setString(3, lastName);
            statement.setString(4, passwordHash);
            return statement.executeUpdate() == 1;
        } catch (SQLException failure) {
            if (failure.getErrorCode() == 1062 || "23505".equals(failure.getSQLState())) {
                return false;
            }
            throw failure;
        }
    }

    public static boolean hasMinimumPasswordLength(String password) {
        return password.codePointCount(0, password.length()) >= MIN_PASSWORD_LENGTH;
    }

    public static boolean authenticate(String username, String password)
            throws SQLException, GeneralSecurityException {
        return signIn(username, password).isPresent();
    }

    public static Optional<Account> signIn(String username, String password)
            throws SQLException, GeneralSecurityException {
        String sql = """
                SELECT username, first_name, last_name, created_at, password_hash FROM users
                WHERE username = ? AND deleted_at IS NULL
                """;
        String storedHash;
        Account account;
        try (var connection = Database.connect();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (var result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                storedHash = result.getString("password_hash");
                account = new Account(result.getString("username"), result.getString("first_name"),
                        result.getString("last_name"), result.getTimestamp("created_at").toInstant());
            }
        }
        return passwordMatches(password, storedHash) ? Optional.of(account) : Optional.empty();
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
