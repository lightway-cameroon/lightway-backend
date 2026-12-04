package cm.lightway.auth.shared.domain.exception;

public class WeakPasswordException extends DomainException {

    public WeakPasswordException(String message) {
        super("WEAK_PASSWORD", message);
    }
}
