package cm.lightway.utilisateurs.user.application.usecases.commands.deleteprofilephoto;

import java.util.UUID;

public record DeleteProfilePhotoInput(
        UUID userId,
        String correlationId,
        String ipAddress
) {
}
