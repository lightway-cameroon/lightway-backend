package cm.lightway.utilisateurs.consent.infrastructure.api.responses;

import cm.lightway.utilisateurs.consent.application.ConsentState;

import java.time.Instant;

public record ConsentResponse(
        String purpose,
        Boolean accepted,
        String textVersion,
        Instant decidedAt
) {

    public static ConsentResponse from(ConsentState state) {
        return new ConsentResponse(state.purpose(), state.accepted(), state.textVersion(), state.decidedAt());
    }
}
