package cm.lightway.auth.shared.domain.services;

import cm.lightway.auth.shared.domain.exception.WeakPasswordException;

import java.util.Locale;
import java.util.Set;

public final class PasswordPolicy {

    public static final int MIN_LENGTH = 10;
    public static final int MAX_LENGTH = 128;

    private static final Set<String> COMMON_PASSWORDS = Set.of(
            "password123",
            "password1234",
            "1234567890",
            "12345678901",
            "123456789012",
            "0000000000",
            "1111111111",
            "azerty1234",
            "azertyuiop",
            "qwerty1234",
            "qwertyuiop",
            "motdepasse",
            "motdepasse1",
            "motdepasse123",
            "admin12345",
            "administrator",
            "changeme12",
            "changeme123",
            "welcome123",
            "letmein123",
            "lightway123",
            "cameroun123"
    );

    private PasswordPolicy() {
    }

    public static void validate(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new WeakPasswordException("Le mot de passe est obligatoire");
        }
        if (rawPassword.length() < MIN_LENGTH) {
            throw new WeakPasswordException("Le mot de passe doit contenir au moins " + MIN_LENGTH + " caractères");
        }
        if (rawPassword.length() > MAX_LENGTH) {
            throw new WeakPasswordException("Le mot de passe ne doit pas dépasser " + MAX_LENGTH + " caractères");
        }
        String normalized = rawPassword.trim().toLowerCase(Locale.ROOT);
        if (COMMON_PASSWORDS.contains(normalized)) {
            throw new WeakPasswordException("Ce mot de passe est trop courant");
        }
    }
}
