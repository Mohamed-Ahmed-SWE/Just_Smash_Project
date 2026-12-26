package justsmash;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * The username and password of the program. They are chosen the first time it runs and saved in a file
 * outside the code. The file has a hash of the password, so nobody can read the password from it.
 */
public class Account {
    public static final int MIN_PASSWORD_LENGTH = 6;
    private static final int ROUNDS = 210_000;
    private static final int HASH_BITS = 256;

    private final Path file;

    public Account(Path file) {
        this.file = file;
    }

    public boolean exists() {
        return Files.exists(file);
    }

    public void create(String username, char[] password) throws IOException {
        if (exists()) {
            throw new IllegalStateException("There is an account already");
        }
        if (username.isBlank() || password.length < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Enter a username, and a password of at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        Properties saved = new Properties();
        saved.setProperty("username", username.strip());
        saved.setProperty("salt", Base64.getEncoder().encodeToString(salt));
        saved.setProperty("password", Base64.getEncoder().encodeToString(hash(password, salt)));
        Files.createDirectories(file.toAbsolutePath().getParent());
        try (Writer writer = Files.newBufferedWriter(file)) {
            saved.store(writer, "Delete this file to choose a new username and password");
        }
    }

    public boolean matches(String username, char[] password) throws IOException {
        Properties saved = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            saved.load(reader);
        }
        try {
            byte[] salt = Base64.getDecoder().decode(saved.getProperty("salt", ""));
            byte[] expected = Base64.getDecoder().decode(saved.getProperty("password", ""));
            boolean samePassword = MessageDigest.isEqual(expected, hash(password, salt));
            return samePassword && username.strip().equals(saved.getProperty("username"));
        } catch (IllegalArgumentException ex) {
            throw new IOException("The file " + file + " is damaged", ex);
        }
    }

    private static byte[] hash(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ROUNDS, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("This Java cannot protect passwords", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
