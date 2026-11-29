package cm.lightway.utilisateurs.user.application.usecases.queries.listusers;

import cm.lightway.utilisateurs.shared.domain.PageResult;

public record ListUsersOutput(PageResult<UserSummary> page) {
}
