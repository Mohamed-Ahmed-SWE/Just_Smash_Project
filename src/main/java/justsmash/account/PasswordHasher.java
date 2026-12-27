package justsmash.account;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Turns a password into a hash that cannot be turned back. */
class PasswordHasher {
    private static final int ROUNDS = 210_000;
    private static final int HASH_BITS = 256;
    private static final int SALT_BYTES = 16;

    byte[] newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    byte[] hash(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ROUNDS, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("This Java cannot protect passwords", ex);
        } finally {
            spec.clearPassword();
        }
    }

    boolean matches(char[] password, byte[] salt, byte[] expected) {
        return MessageDigest.isEqual(expected, hash(password, salt));
    }
}
