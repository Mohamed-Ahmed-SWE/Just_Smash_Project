package justsmash.account;

import java.io.IOException;

/** The username and password that open the program. */
public interface Account {
    boolean exists();

    void create(String username, char[] password) throws IOException;

    boolean matches(String username, char[] password) throws IOException;
}
