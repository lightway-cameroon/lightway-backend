package cm.lightway.auth.shared.application;

import java.time.Instant;
import java.util.UUID;

public interface SessionRevoker {

    void revokeAllForUser(UUID userId, Instant revokedAt);
}
