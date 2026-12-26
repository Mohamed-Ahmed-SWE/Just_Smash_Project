package justsmash.order;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

/** The number and the time at the top of a receipt. */
public record Purchase(int id, LocalDateTime createdAt) {

    public static Purchase startedAt(LocalDateTime time) {
        return new Purchase(ThreadLocalRandom.current().nextInt(15020, 95820), time);
    }
}
