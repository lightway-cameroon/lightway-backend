package cm.lightway.auth.account.application.usecases.commands.syncaccountstatus;

import cm.lightway.auth.account.domain.enums.AccountStatus;

import java.time.Instant;
import java.util.UUID;

public record SyncAccountStatusInput(
        UUID userId,
        AccountStatus newStatus,
        Instant occurredAt
) {
}
