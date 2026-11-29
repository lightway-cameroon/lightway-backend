package cm.lightway.utilisateurs.user.domain.valueobjects;

import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;

import java.util.regex.Pattern;

public record PersonName(String value) {

    public static final int MAX_LENGTH = 120;
    private static final Pattern PATTERN = Pattern.compile("[\\p{L}][\\p{L}\\p{M} .'-]*");

    public PersonName {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("Le nom est obligatoire");
        }
        String normalized = value.trim().replaceAll("\\s+", " ");
        if (normalized.length() > MAX_LENGTH || !PATTERN.matcher(normalized).matches()) {
            throw new DomainValidationException("Le nom est invalide");
        }
        value = normalized;
    }
}
