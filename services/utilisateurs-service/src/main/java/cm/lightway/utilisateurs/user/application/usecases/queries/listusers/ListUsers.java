package cm.lightway.utilisateurs.user.application.usecases.queries.listusers;

import cm.lightway.utilisateurs.shared.domain.PageQuery;
import cm.lightway.utilisateurs.shared.domain.PageResult;
import cm.lightway.utilisateurs.user.application.ActiveAdministrator;
import cm.lightway.utilisateurs.user.domain.enums.Role;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;
import cm.lightway.utilisateurs.user.domain.repositories.UserSearchCriteria;

public final class ListUsers {

    private final UserRepository users;

    public ListUsers(UserRepository users) {
        this.users = users;
    }

    public ListUsersOutput execute(ListUsersInput input) {
        ActiveAdministrator.require(users, input.actorId());
        PageQuery query = new PageQuery(input.page(), input.size());
        var found = users.search(new UserSearchCriteria(
                input.status(),
                input.emailContains(),
                input.actorId(),
                Role.SUPER_ADMINISTRATEUR,
                query
        ));
        PageResult<UserSummary> page = new PageResult<>(
                found.items().stream().map(UserSummary::from).toList(),
                found.page(),
                found.size(),
                found.totalElements()
        );
        return new ListUsersOutput(page);
    }
}
