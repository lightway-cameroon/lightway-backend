package cm.lightway.utilisateurs.user.domain.entities;

import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;

import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;

public final class ProfilePhoto {

    public static final int MAX_BYTES = 2 * 1024 * 1024;

    private final UUID userId;
    private final String contentType;
    private final byte[] content;
    private final Instant updatedAt;

    private ProfilePhoto(UUID userId, String contentType, byte[] content, Instant updatedAt) {
        this.userId = userId;
        this.contentType = contentType;
        this.content = content;
        this.updatedAt = updatedAt;
    }

    public static ProfilePhoto accept(UUID userId, byte[] content, Instant now) {
        if (userId == null) {
            throw new DomainValidationException("L'utilisateur est obligatoire");
        }
        if (content == null || content.length == 0) {
            throw new DomainValidationException("La photo de profil est obligatoire");
        }
        if (content.length > MAX_BYTES) {
            throw new DomainValidationException("La photo de profil dépasse 2 Mo");
        }
        String contentType = detectContentType(content);
        if (contentType == null) {
            throw new DomainValidationException("La photo de profil doit être au format JPEG, PNG ou WebP");
        }
        return new ProfilePhoto(userId, contentType, Arrays.copyOf(content, content.length), now);
    }

    public static ProfilePhoto restore(UUID userId, String contentType, byte[] content, Instant updatedAt) {
        return new ProfilePhoto(userId, contentType, Arrays.copyOf(content, content.length), updatedAt);
    }

    static String detectContentType(byte[] content) {
        if (isJpeg(content)) {
            return "image/jpeg";
        }
        if (isPng(content)) {
            return "image/png";
        }
        if (isWebp(content)) {
            return "image/webp";
        }
        return null;
    }

    private static boolean isJpeg(byte[] content) {
        return content.length >= 3
                && content[0] == (byte) 0xFF
                && content[1] == (byte) 0xD8
                && content[2] == (byte) 0xFF;
    }

    private static boolean isPng(byte[] content) {
        return content.length >= 8
                && content[0] == (byte) 0x89
                && content[1] == 0x50
                && content[2] == 0x4E
                && content[3] == 0x47
                && content[4] == 0x0D
                && content[5] == 0x0A
                && content[6] == 0x1A
                && content[7] == 0x0A;
    }

    private static boolean isWebp(byte[] content) {
        return content.length >= 12
                && content[0] == 'R'
                && content[1] == 'I'
                && content[2] == 'F'
                && content[3] == 'F'
                && content[8] == 'W'
                && content[9] == 'E'
                && content[10] == 'B'
                && content[11] == 'P';
    }

    public UUID userId() {
        return userId;
    }

    public String contentType() {
        return contentType;
    }

    public byte[] content() {
        return Arrays.copyOf(content, content.length);
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
