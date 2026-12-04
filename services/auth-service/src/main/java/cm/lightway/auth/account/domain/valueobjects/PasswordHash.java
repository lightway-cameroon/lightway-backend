package cm.lightway.auth.account.domain.valueobjects;

import cm.lightway.auth.shared.domain.exception.DomainValidationException;

import java.util.Objects;

public final class PasswordHash {

    private final String value;

    private PasswordHash(String value) {
        this.value = value;
    }

    public static PasswordHash of(String encoded) {
        if (encoded == null || encoded.isBlank()) {
            throw new DomainValidationException("L'empreinte du mot de passe est obligatoire");
        }
        return new PasswordHash(encoded);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PasswordHash other)) {
            return false;
        }
        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
