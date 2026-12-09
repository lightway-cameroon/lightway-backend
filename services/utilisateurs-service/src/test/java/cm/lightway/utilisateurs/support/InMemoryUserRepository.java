package cm.lightway.utilisateurs.support;

import cm.lightway.utilisateurs.shared.domain.PageResult;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;
import cm.lightway.utilisateurs.user.domain.repositories.UserSearchCriteria;
import cm.lightway.utilisateurs.user.domain.valueobjects.Email;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public final class InMemoryUserRepository implements UserRepository {

    private final List<User> users = new ArrayList<>();

    @Override
    public Optional<User> findById(UUID id) {
        return users.stream().filter(user -> user.id().equals(id)).findFirst();
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return users.stream().filter(user -> user.email().equals(email)).findFirst();
    }

    @Override
    public User save(User user) {
        users.removeIf(existing -> existing.id().equals(user.id()));
        users.add(user);
        return user;
    }

    @Override
    public PageResult<User> search(UserSearchCriteria criteria) {
        List<User> filtered = users.stream()
                .filter(user -> criteria.status() == null || user.status() == criteria.status())
                .filter(user -> {
                    if (criteria.emailContains() == null || criteria.emailContains().isBlank()) {
                        return true;
                    }
                    return user.email().value().contains(criteria.emailContains().trim().toLowerCase(Locale.ROOT));
                })
                .filter(user -> criteria.excludeUserId() == null || !user.id().equals(criteria.excludeUserId()))
                .filter(user -> criteria.excludedRole() == null || user.role() != criteria.excludedRole())
                .sorted(Comparator.comparing(User::createdAt).reversed())
                .toList();
        int from = Math.min(criteria.page().page() * criteria.page().size(), filtered.size());
        int to = Math.min(from + criteria.page().size(), filtered.size());
        return new PageResult<>(filtered.subList(from, to), criteria.page().page(), criteria.page().size(), filtered.size());
    }
}
