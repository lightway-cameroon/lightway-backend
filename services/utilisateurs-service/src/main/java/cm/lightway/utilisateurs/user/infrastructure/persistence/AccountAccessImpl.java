package cm.lightway.utilisateurs.user.infrastructure.persistence;

import cm.lightway.utilisateurs.shared.application.AccountAccess;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AccountAccessImpl implements AccountAccess {

    private final UserRepository users;

    public AccountAccessImpl(UserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<AccountAccessView> find(UUID userId) {
        return users.findById(userId)
                .map(user -> new AccountAccessView(user.id(), user.role().name(), user.status().name()));
    }
}
