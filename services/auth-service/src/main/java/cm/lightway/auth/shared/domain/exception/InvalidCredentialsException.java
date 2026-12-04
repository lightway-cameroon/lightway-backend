package cm.lightway.auth.shared.domain.exception;

public class InvalidCredentialsException extends DomainException {

    public InvalidCredentialsException() {
        super("INVALID_CREDENTIALS", "Identifiants invalides");
    }
}
