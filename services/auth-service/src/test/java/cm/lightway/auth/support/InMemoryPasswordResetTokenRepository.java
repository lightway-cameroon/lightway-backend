package cm.lightway.auth.support;

import cm.lightway.auth.passwordreset.domain.entities.PasswordResetToken;
import cm.lightway.auth.passwordreset.domain.repositories.PasswordResetTokenRepository;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryPasswordResetTokenRepository implements PasswordResetTokenRepository {

    private final Map<UUID, PasswordResetToken> store = new LinkedHashMap<>();

    @Override
    public PasswordResetToken save(PasswordResetToken token) {
        store.put(token.id(), token);
        return token;
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(String tokenHash) {
        return store.values().stream()
                .filter(token -> token.tokenHash().equals(tokenHash))
                .findFirst();
    }

    @Override
    public void markAllPendingUsedForUser(UUID userId, Instant usedAt) {
        store.values().stream()
                .filter(token -> token.userId().equals(userId) && !token.isUsed())
                .forEach(token -> token.markUsed(usedAt));
    }

    @Override
    public void deleteByUserId(UUID userId) {
        store.entrySet().removeIf(entry -> entry.getValue().userId().equals(userId));
    }

    @Override
    public long deleteExpiredOrUsedBefore(Instant cutoff) {
        long before = store.size();
        store.entrySet().removeIf(entry -> {
            PasswordResetToken token = entry.getValue();
            return token.expiresAt().isBefore(cutoff)
                    || (token.usedAt() != null && token.usedAt().isBefore(cutoff));
        });
        return before - store.size();
    }
}
