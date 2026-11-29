package cm.lightway.utilisateurs.consent.application.usecases.commands.setconsent;

import cm.lightway.utilisateurs.consent.domain.enums.ConsentPurpose;

import java.util.UUID;

public record SetConsentInput(
        UUID userId,
        ConsentPurpose purpose,
        boolean accepted,
        String textVersion,
        String correlationId,
        String ipAddress
) {
}
