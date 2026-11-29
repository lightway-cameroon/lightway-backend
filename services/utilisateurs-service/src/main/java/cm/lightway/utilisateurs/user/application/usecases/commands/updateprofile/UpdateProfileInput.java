package cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile;

import java.util.UUID;

public record UpdateProfileInput(
        UUID userId,
        String name,
        String phone,
        String correlationId,
        String ipAddress
) {
}
