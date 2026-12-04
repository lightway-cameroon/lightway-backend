package cm.lightway.auth.session.application.usecases.commands.logout;

import cm.lightway.auth.session.domain.repositories.RefreshTokenRepository;
import cm.lightway.auth.shared.domain.security.Sha256;

import java.time.Clock;

public class Logout {

    private final RefreshTokenRepository refreshTokens;
    private final Clock clock;

    public Logout(RefreshTokenRepository refreshTokens, Clock clock) {
        this.refreshTokens = refreshTokens;
        this.clock = clock;
    }

    public void execute(LogoutInput input) {
        if (input.refreshToken() == null || input.refreshToken().isBlank()) {
            return;
        }
        String hash = Sha256.hash(input.refreshToken().trim());
        refreshTokens.findByTokenHash(hash)
                .ifPresent(token -> refreshTokens.revokeFamily(token.familyId(), clock.instant()));
    }
}
