package cm.lightway.utilisateurs.consent.application;

import java.time.Instant;

public record ConsentState(
        String purpose,
        Boolean accepted,
        String textVersion,
        Instant decidedAt
) {
}
