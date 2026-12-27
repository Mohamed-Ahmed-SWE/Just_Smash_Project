package justsmash.account;

import java.io.IOException;

/** The public login for anyone who wants to try the program. It is also written in the README. */
public final class DemoAccount {
    public static final String USERNAME = "cashier";
    public static final String PASSWORD = "smash123";

    private DemoAccount() {
    }

    public static void createIn(Account account) throws IOException {
        account.create(USERNAME, PASSWORD.toCharArray());
    }

    public static boolean isIn(Account account) throws IOException {
        return account.exists() && account.matches(USERNAME, PASSWORD.toCharArray());
    }
}
