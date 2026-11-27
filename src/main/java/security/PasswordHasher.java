package security;

import org.mindrot.jbcrypt.BCrypt;
import util.AppException;

public final class PasswordHasher {
    private static final int COST = 12;

    private PasswordHasher() {
    }

    public static String hash(String plain) {
        if (plain == null || plain.length() < 6) {
            throw new AppException("A senha deve ter pelo menos 6 caracteres.");
        }
        return BCrypt.hashpw(plain, BCrypt.gensalt(COST));
    }

    public static boolean matches(String plain, String hash) {
        if (plain == null || hash == null || hash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plain, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
