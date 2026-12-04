package cm.lightway.utilisateurs.consent.domain.entities;

import cm.lightway.utilisateurs.consent.domain.enums.ConsentPurpose;
import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;

import java.time.Instant;
import java.util.UUID;

public final class Consent {

    private final UUID id;
    private final UUID userId;
    private final ConsentPurpose purpose;
    private final boolean accepted;
    private final String textVersion;
    private final Instant decidedAt;

    private Consent(
            UUID id,
            UUID userId,
            ConsentPurpose purpose,
            boolean accepted,
            String textVersion,
            Instant decidedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.purpose = purpose;
        this.accepted = accepted;
        this.textVersion = textVersion;
        this.decidedAt = decidedAt;
    }

    public static Consent record(
            UUID id,
            UUID userId,
            ConsentPurpose purpose,
            boolean accepted,
            String textVersion,
            Instant decidedAt
    ) {
        if (purpose == null) {
            throw new DomainValidationException("La finalité est obligatoire");
        }
        if (textVersion == null || textVersion.isBlank()) {
            throw new DomainValidationException("La version du texte légal est obligatoire");
        }
        String version = textVersion.trim();
        if (version.length() > 64) {
            throw new DomainValidationException("La version du texte légal dépasse 64 caractères");
        }
        return new Consent(id, userId, purpose, accepted, version, decidedAt);
    }

    public UUID id() {
        return id;
    }

    public UUID userId() {
        return userId;
    }

    public ConsentPurpose purpose() {
        return purpose;
    }

    public boolean accepted() {
        return accepted;
    }

    public String textVersion() {
        return textVersion;
    }

    public Instant decidedAt() {
        return decidedAt;
    }
}
