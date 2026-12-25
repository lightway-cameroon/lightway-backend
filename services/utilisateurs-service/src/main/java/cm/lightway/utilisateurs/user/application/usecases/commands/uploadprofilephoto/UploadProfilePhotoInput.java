package cm.lightway.utilisateurs.user.application.usecases.commands.uploadprofilephoto;

import java.util.UUID;

public record UploadProfilePhotoInput(
        UUID userId,
        byte[] content,
        String correlationId,
        String ipAddress
) {
}
