package cm.lightway.utilisateurs.user.domain.valueobjects;

import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;

import java.util.regex.Pattern;

public record PhoneNumber(String value) {

    private static final Pattern PATTERN = Pattern.compile("\\+?[0-9][0-9 .()-]{5,19}");

    public PhoneNumber {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("Le numéro de téléphone est invalide");
        }
        String normalized = value.trim();
        if (!PATTERN.matcher(normalized).matches()) {
            throw new DomainValidationException("Le numéro de téléphone est invalide");
        }
        value = normalized;
    }

    public static PhoneNumber optional(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return new PhoneNumber(raw);
    }
}
