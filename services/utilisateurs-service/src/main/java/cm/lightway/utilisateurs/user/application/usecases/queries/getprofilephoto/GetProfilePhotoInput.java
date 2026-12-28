package cm.lightway.utilisateurs.user.application.usecases.queries.getprofilephoto;

import java.util.UUID;

public record GetProfilePhotoInput(UUID requesterId, UUID userId) {
}
