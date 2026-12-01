package cm.lightway.auth.session.application.usecases.commands.revokeusersessions;

import cm.lightway.auth.session.domain.repositories.RefreshTokenRepository;

import java.time.Clock;
import java.time.Instant;

public class RevokeUserSessions {

    private final RefreshTokenRepository refreshTokens;
    private final Clock clock;

    public RevokeUserSessions(RefreshTokenRepository refreshTokens, Clock clock) {
        this.refreshTokens = refreshTokens;
        this.clock = clock;
    }

    public void execute(RevokeUserSessionsInput input) {
        Instant effectiveTime = input.revokedAt() != null ? input.revokedAt() : clock.instant();
        refreshTokens.revokeAllForUser(input.userId(), effectiveTime);
    }
}
