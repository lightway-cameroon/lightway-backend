package cm.lightway.utilisateurs.user.application.usecases.queries.getuserbyid;

import java.util.UUID;

public record GetUserByIdInput(UUID userId, UUID actorId) {
}
