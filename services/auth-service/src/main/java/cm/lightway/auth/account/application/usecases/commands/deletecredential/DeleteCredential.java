package cm.lightway.auth.account.application.usecases.commands.deletecredential;

import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.shared.application.SessionRevoker;

import java.time.Clock;
import java.time.Instant;

public class DeleteCredential {

    private final CredentialRepository credentials;
    private final SessionRevoker sessionRevoker;
    private final Clock clock;

    public DeleteCredential(
            CredentialRepository credentials,
            SessionRevoker sessionRevoker,
            Clock clock
    ) {
        this.credentials = credentials;
        this.sessionRevoker = sessionRevoker;
        this.clock = clock;
    }

    public void execute(DeleteCredentialInput input) {
        Instant effectiveTime = input.occurredAt() != null ? input.occurredAt() : clock.instant();
        sessionRevoker.revokeAllForUser(input.userId(), effectiveTime);
        credentials.deleteByUserId(input.userId());
    }
}
