package justsmash.account;

/** The user has to wait before the next try. */
public class TooManyTriesException extends RuntimeException {

    public TooManyTriesException(long secondsLeft) {
        super("Too many wrong tries. Wait " + secondsLeft + " seconds");
    }
}
