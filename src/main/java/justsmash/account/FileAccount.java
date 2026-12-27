package justsmash.account;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Properties;

/** Keeps the account in a file. The file has a hash of the password, so nobody can read the password from it. */
public class FileAccount implements Account {
    public static final int MIN_PASSWORD_LENGTH = 6;

    private final Path file;
    private final PasswordHasher hasher = new PasswordHasher();

    public FileAccount(Path file) {
        this.file = file;
    }

    @Override
    public boolean exists() {
        return Files.exists(file);
    }

    @Override
    public void create(String username, char[] password) throws IOException {
        if (exists()) {
            throw new IllegalStateException("There is an account already");
        }
        if (username.isBlank() || password.length < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Enter a username, and a password of at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        byte[] salt = hasher.newSalt();
        Properties saved = new Properties();
        saved.setProperty("username", username.strip());
        saved.setProperty("salt", Base64.getEncoder().encodeToString(salt));
        saved.setProperty("password", Base64.getEncoder().encodeToString(hasher.hash(password, salt)));
        Files.createDirectories(file.toAbsolutePath().getParent());
        try (Writer writer = Files.newBufferedWriter(file)) {
            saved.store(writer, "The account of Just Smash");
        }
    }

    @Override
    public boolean matches(String username, char[] password) throws IOException {
        Properties saved = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            saved.load(reader);
        }
        try {
            byte[] salt = Base64.getDecoder().decode(saved.getProperty("salt", ""));
            byte[] expected = Base64.getDecoder().decode(saved.getProperty("password", ""));
            boolean samePassword = hasher.matches(password, salt, expected);
            return samePassword && username.strip().equals(saved.getProperty("username"));
        } catch (IllegalArgumentException ex) {
            throw new IOException("The file " + file + " is damaged", ex);
        }
    }
}
