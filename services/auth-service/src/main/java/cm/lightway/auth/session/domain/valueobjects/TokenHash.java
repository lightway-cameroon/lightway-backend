package cm.lightway.auth.session.domain.valueobjects;

import cm.lightway.auth.shared.domain.exception.DomainValidationException;

import java.util.Objects;

public final class TokenHash {

    private final String value;

    private TokenHash(String value) {
        this.value = value;
    }

    public static TokenHash of(String hash) {
        if (hash == null || hash.isBlank()) {
            throw new DomainValidationException("L'empreinte du jeton est obligatoire");
        }
        return new TokenHash(hash);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TokenHash other)) {
            return false;
        }
        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
