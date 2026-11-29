package cm.lightway.utilisateurs.user.domain.repositories;

import cm.lightway.utilisateurs.shared.domain.PageResult;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.valueobjects.Email;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(Email email);

    User save(User user);

    PageResult<User> search(UserSearchCriteria criteria);
}
