package cm.lightway.utilisateurs.user.domain.repositories;

import cm.lightway.utilisateurs.shared.domain.PageQuery;
import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.domain.enums.Role;

import java.util.UUID;

public record UserSearchCriteria(
        AccountStatus status,
        String emailContains,
        UUID excludeUserId,
        Role excludedRole,
        PageQuery page
) {
}
