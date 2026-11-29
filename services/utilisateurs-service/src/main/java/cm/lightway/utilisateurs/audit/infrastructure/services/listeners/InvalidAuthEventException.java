package cm.lightway.utilisateurs.audit.infrastructure.services.listeners;

public class InvalidAuthEventException extends RuntimeException {

    public InvalidAuthEventException(String message) {
        super(message);
    }
}
