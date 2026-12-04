package cm.lightway.utilisateurs.user.domain.services;

import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.domain.exceptions.ForbiddenOperationException;
import cm.lightway.utilisateurs.user.domain.exceptions.InvalidStatusChangeException;

import java.util.UUID;

public final class AccountStatusPolicy {

    private AccountStatusPolicy() {
    }

    public static void assertCanSuspend(UUID userId, AccountStatus status, UUID actorId) {
        if (actorId == null || actorId.equals(userId)) {
            throw new ForbiddenOperationException("Un administrateur ne peut pas se suspendre lui-même");
        }
        if (status == AccountStatus.SUPPRIME) {
            throw new InvalidStatusChangeException("Un compte supprimé ne peut pas être suspendu");
        }
        if (status != AccountStatus.ACTIF) {
            throw new InvalidStatusChangeException("Seul un compte actif peut être suspendu");
        }
    }

    public static void assertCanReactivate(UUID userId, AccountStatus status, UUID actorId) {
        if (actorId == null) {
            throw new ForbiddenOperationException("La réactivation exige un administrateur");
        }
        if (status == AccountStatus.SUPPRIME) {
            throw new InvalidStatusChangeException("La suppression est irréversible");
        }
        if (status != AccountStatus.SUSPENDU) {
            throw new InvalidStatusChangeException("Seul un compte suspendu peut être réactivé");
        }
    }

    public static void assertCanDelete(UUID userId, AccountStatus status, UUID actorId, boolean compensation) {
        if (!compensation && actorId != null && actorId.equals(userId)) {
            throw new ForbiddenOperationException("Un administrateur ne peut pas se supprimer lui-même");
        }
        if (!compensation && actorId == null) {
            throw new ForbiddenOperationException("La suppression exige un administrateur");
        }
        if (status == AccountStatus.SUPPRIME) {
            throw new InvalidStatusChangeException("La suppression est irréversible");
        }
        if (status != AccountStatus.ACTIF && status != AccountStatus.SUSPENDU) {
            throw new InvalidStatusChangeException("Ce compte ne peut pas être supprimé");
        }
    }
}
