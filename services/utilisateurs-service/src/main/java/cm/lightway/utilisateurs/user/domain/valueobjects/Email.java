package cm.lightway.utilisateurs.user.domain.valueobjects;

import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;

import java.util.Locale;
import java.util.regex.Pattern;

public record Email(String value) {

    private static final Pattern PATTERN = Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$");
    private static final int MAX_LENGTH = 254;

    public Email {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("L'e-mail est obligatoire");
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > MAX_LENGTH || !PATTERN.matcher(normalized).matches()) {
            throw new DomainValidationException("L'e-mail est invalide");
        }
        value = normalized;
    }
}
