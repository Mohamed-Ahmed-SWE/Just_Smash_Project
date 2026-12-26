package justsmash;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/** Stops password guessing: after 5 wrong passwords in a row, the user has to wait. */
public class LoginLimit {
    private static final int MOST_TRIES = 5;
    private static final Duration WAIT = Duration.ofSeconds(30);

    private final Clock clock;
    private int wrongTries;
    private Instant openAgain = Instant.MIN;

    public LoginLimit(Clock clock) {
        this.clock = clock;
    }

    /** The seconds left to wait, or zero when the user can try now. */
    public long secondsLeft() {
        Instant now = clock.instant();
        return now.isBefore(openAgain) ? Duration.between(now, openAgain).toSeconds() + 1 : 0;
    }

    public void wrongPassword() {
        wrongTries++;
        if (wrongTries == MOST_TRIES) {
            wrongTries = 0;
            openAgain = clock.instant().plus(WAIT);
        }
    }
}
