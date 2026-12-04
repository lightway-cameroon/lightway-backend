package cm.lightway.auth.account.application.usecases.commands.syncaccountstatus;

import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.AccountStatus;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.shared.application.SessionRevoker;

import java.time.Clock;
import java.time.Instant;

public class SyncAccountStatus {

    private final CredentialRepository credentials;
    private final SessionRevoker sessionRevoker;
    private final Clock clock;

    public SyncAccountStatus(
            CredentialRepository credentials,
            SessionRevoker sessionRevoker,
            Clock clock
    ) {
        this.credentials = credentials;
        this.sessionRevoker = sessionRevoker;
        this.clock = clock;
    }

    public void execute(SyncAccountStatusInput input) {
        Credential credential = credentials.findByUserId(input.userId()).orElse(null);
        if (credential == null) {
            return;
        }
        Instant effectiveTime = input.occurredAt() != null ? input.occurredAt() : clock.instant();
        if (!credential.syncStatus(input.newStatus(), effectiveTime)) {
            return;
        }
        credentials.save(credential);
        if (input.newStatus() != AccountStatus.ACTIF) {
            sessionRevoker.revokeAllForUser(input.userId(), effectiveTime);
        }
    }
}
