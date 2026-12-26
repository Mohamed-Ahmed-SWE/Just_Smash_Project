package justsmash;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AccountTest {
    private static final String PASSWORD = "for-tests-only";

    @TempDir
    private Path folder;
    private Path file;
    private Account account;

    @BeforeEach
    void setUp() {
        file = folder.resolve("data").resolve("account.properties");
        account = new Account(file);
    }

    @Test
    void acceptsOnlyTheExactUsernameAndPassword() throws IOException {
        assertFalse(account.exists());
        account.create("cashier", PASSWORD.toCharArray());
        assertTrue(account.exists());
        assertTrue(account.matches("cashier", PASSWORD.toCharArray()));
        assertFalse(account.matches("xcashierx", PASSWORD.toCharArray()));
        assertFalse(account.matches("cashier", ("x" + PASSWORD + "x").toCharArray()));
    }

    @Test
    void doesNotSaveThePasswordItself() throws IOException {
        account.create("cashier", PASSWORD.toCharArray());
        assertFalse(Files.readString(file).contains(PASSWORD));
    }

    @Test
    void refusesAShortPasswordAndASecondAccount() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> account.create("cashier", "12345".toCharArray()));
        assertThrows(IllegalArgumentException.class, () -> account.create(" ", PASSWORD.toCharArray()));
        assertFalse(account.exists());
        account.create("cashier", PASSWORD.toCharArray());
        assertThrows(IllegalStateException.class, () -> account.create("other", PASSWORD.toCharArray()));
    }

    @Test
    void aDamagedFileIsNotALogin() throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, "username=cashier\n");
        assertThrows(IOException.class, () -> account.matches("cashier", PASSWORD.toCharArray()));
    }
}
