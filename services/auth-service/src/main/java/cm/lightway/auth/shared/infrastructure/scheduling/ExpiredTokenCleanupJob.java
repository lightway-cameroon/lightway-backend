package cm.lightway.auth.shared.infrastructure.scheduling;

import cm.lightway.auth.passwordreset.domain.repositories.PasswordResetTokenRepository;
import cm.lightway.auth.session.domain.repositories.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Component
public class ExpiredTokenCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(ExpiredTokenCleanupJob.class);
    private static final Duration RETENTION_AFTER_EXPIRY = Duration.ofDays(1);

    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final Clock clock;

    public ExpiredTokenCleanupJob(
            RefreshTokenRepository refreshTokens,
            PasswordResetTokenRepository resetTokens,
            Clock clock
    ) {
        this.refreshTokens = refreshTokens;
        this.resetTokens = resetTokens;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.cleanup.cron:0 0 3 * * *}", zone = "UTC")
    @Transactional
    public void purgeExpiredTokens() {
        Instant cutoff = clock.instant().minus(RETENTION_AFTER_EXPIRY);
        long deletedRefresh = refreshTokens.deleteExpiredOrRevokedBefore(cutoff);
        long deletedReset = resetTokens.deleteExpiredOrUsedBefore(cutoff);
        if (deletedRefresh > 0 || deletedReset > 0) {
            log.info("Nettoyage des jetons expirés : {} refresh, {} reset", deletedRefresh, deletedReset);
        }
    }
}
