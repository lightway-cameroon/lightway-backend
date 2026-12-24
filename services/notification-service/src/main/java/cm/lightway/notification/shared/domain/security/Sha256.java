package cm.lightway.notification.shared.domain.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

public final class Sha256 {

    private Sha256() {
    }

    public static String hash(String value) {
        if (value == null) {
            throw new IllegalArgumentException("La valeur à hacher est obligatoire");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Algorithme SHA-256 indisponible", exception);
        }
    }

    public static String hashNormalizedEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return hash(email.trim().toLowerCase(Locale.ROOT));
    }
}
