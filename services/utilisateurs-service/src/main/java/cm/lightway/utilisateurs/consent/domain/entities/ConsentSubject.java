package cm.lightway.utilisateurs.consent.domain.entities;

import java.util.UUID;

/**
 * Projection locale du compte, alimentée par les événements du module user.
 * Le module consentement ne lit pas le dépôt des utilisateurs.
 */
public final class ConsentSubject {

    private final UUID userId;
    private final String role;
    private String status;

    public ConsentSubject(UUID userId, String role, String status) {
        this.userId = userId;
        this.role = role;
        this.status = status;
    }

    public void changeStatus(String status) {
        this.status = status;
    }

    public boolean canConsent() {
        return "CONDUCTEUR".equals(role) && "ACTIF".equals(status);
    }

    public UUID userId() {
        return userId;
    }

    public String role() {
        return role;
    }

    public String status() {
        return status;
    }
}
