package cm.lightway.utilisateurs.user.domain.repositories;

import cm.lightway.utilisateurs.shared.domain.PageQuery;
import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;

public record UserSearchCriteria(AccountStatus status, String emailContains, PageQuery page) {
}
