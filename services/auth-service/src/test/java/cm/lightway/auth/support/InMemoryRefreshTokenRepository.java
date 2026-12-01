package cm.lightway.auth.support;

import cm.lightway.auth.session.domain.entities.RefreshToken;
import cm.lightway.auth.session.domain.repositories.RefreshTokenRepository;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryRefreshTokenRepository implements RefreshTokenRepository {

    private final Map<UUID, RefreshToken> store = new LinkedHashMap<>();

    @Override
    public RefreshToken save(RefreshToken token) {
        store.put(token.id(), token);
        return token;
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return store.values().stream()
                .filter(token -> token.tokenHash().value().equals(tokenHash))
                .findFirst();
    }

    @Override
    public void revokeFamily(UUID familyId, Instant revokedAt) {
        store.values().stream()
                .filter(token -> token.familyId().equals(familyId))
                .forEach(token -> token.revoke(revokedAt));
    }

    @Override
    public void revokeAllForUser(UUID userId, Instant revokedAt) {
        store.values().stream()
                .filter(token -> token.userId().equals(userId))
                .forEach(token -> token.revoke(revokedAt));
    }

    @Override
    public long deleteExpiredOrRevokedBefore(Instant cutoff) {
        long before = store.size();
        store.entrySet().removeIf(entry -> {
            RefreshToken token = entry.getValue();
            return token.expiresAt().isBefore(cutoff)
                    || (token.revokedAt() != null && token.revokedAt().isBefore(cutoff));
        });
        return before - store.size();
    }

    public Map<UUID, RefreshToken> all() {
        return store;
    }
}
