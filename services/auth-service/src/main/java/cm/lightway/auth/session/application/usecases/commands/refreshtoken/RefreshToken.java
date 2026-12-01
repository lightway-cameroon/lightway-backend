package cm.lightway.auth.session.application.usecases.commands.refreshtoken;

import cm.lightway.auth.session.application.services.SessionTokenService;
import cm.lightway.auth.session.domain.exceptions.InvalidRefreshTokenException;
import cm.lightway.auth.session.domain.exceptions.RefreshTokenReuseException;
import cm.lightway.auth.session.domain.repositories.RefreshTokenRepository;
import cm.lightway.auth.shared.application.CredentialAccess;
import cm.lightway.auth.shared.application.CredentialAccess.CredentialView;
import cm.lightway.auth.shared.application.IssuedTokens;
import cm.lightway.auth.shared.domain.exception.AccountSuspendedException;
import cm.lightway.auth.shared.domain.security.Sha256;

import java.time.Clock;
import java.time.Instant;

public class RefreshToken {

    private final RefreshTokenRepository refreshTokens;
    private final CredentialAccess credentials;
    private final SessionTokenService tokenService;
    private final Clock clock;

    public RefreshToken(
            RefreshTokenRepository refreshTokens,
            CredentialAccess credentials,
            SessionTokenService tokenService,
            Clock clock
    ) {
        this.refreshTokens = refreshTokens;
        this.credentials = credentials;
        this.tokenService = tokenService;
        this.clock = clock;
    }

    public RefreshTokenOutput execute(RefreshTokenInput input) {
        if (input.refreshToken() == null || input.refreshToken().isBlank()) {
            throw new InvalidRefreshTokenException();
        }
        Instant now = clock.instant();
        String hash = Sha256.hash(input.refreshToken().trim());
        cm.lightway.auth.session.domain.entities.RefreshToken current = refreshTokens.findByTokenHash(hash)
                .orElseThrow(InvalidRefreshTokenException::new);

        if (current.isUsed() || current.isRevoked()) {
            refreshTokens.revokeFamily(current.familyId(), now);
            throw new RefreshTokenReuseException();
        }
        if (current.isExpiredAt(now)) {
            throw new InvalidRefreshTokenException();
        }

        CredentialView credential = credentials.findByUserId(current.userId()).orElse(null);
        if (credential == null || !credential.isActive()) {
            refreshTokens.revokeFamily(current.familyId(), now);
            throw new AccountSuspendedException();
        }

        current.markUsed(now);
        refreshTokens.save(current);

        IssuedTokens next = tokenService.issueInFamily(credential.userId(), credential.role(), current.familyId());
        return new RefreshTokenOutput(next);
    }
}
