package justsmash.account;

import java.io.IOException;
import java.time.Clock;

/** Stands in front of another account, and stops password guessing before it reaches that account. */
public class ProtectedAccount implements Account {
    private final Account account;
    private final LoginLimit limit;

    public ProtectedAccount(Account account, Clock clock) {
        this.account = account;
        this.limit = new LoginLimit(clock);
    }

    @Override
    public boolean exists() {
        return account.exists();
    }

    @Override
    public void create(String username, char[] password) throws IOException {
        account.create(username, password);
    }

    @Override
    public boolean matches(String username, char[] password) throws IOException {
        if (limit.secondsLeft() > 0) {
            throw new TooManyTriesException(limit.secondsLeft());
        }
        boolean matches = account.matches(username, password);
        if (!matches) {
            limit.wrongPassword();
        }
        return matches;
    }
}
