package cm.lightway.utilisateurs.user.application.usecases.queries.listusers;

import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;

import java.util.UUID;

public record ListUsersInput(
        UUID actorId,
        AccountStatus status,
        String emailContains,
        int page,
        int size
) {
}
