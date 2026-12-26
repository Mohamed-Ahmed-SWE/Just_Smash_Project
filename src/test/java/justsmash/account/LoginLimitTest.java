package justsmash.account;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LoginLimitTest {
    private Instant now = Instant.parse("2026-01-01T00:00:00Z");
    private final LoginLimit limit = new LoginLimit(new Clock() {
        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    });

    @Test
    void fiveWrongPasswordsNeedAWait() {
        for (int i = 0; i < 4; i++) {
            limit.wrongPassword();
        }
        assertEquals(0, limit.secondsLeft());
        limit.wrongPassword();
        assertTrue(limit.secondsLeft() > 0);
        now = now.plusSeconds(30);
        assertEquals(0, limit.secondsLeft());
    }
}
