package cm.lightway.utilisateurs.shared.application;

import java.util.Optional;
import java.util.UUID;

/**
 * Lecture minimale du compte pour refuser un jeton encore valide
 * alors que le compte est suspendu ou supprimé.
 */
public interface AccountAccess {

    Optional<AccountAccessView> find(UUID userId);

    record AccountAccessView(UUID id, String role, String status) {
    }
}
