package cm.lightway.auth.shared.domain.exception;

public class DomainValidationException extends DomainException {

    public DomainValidationException(String message) {
        super("VALIDATION_FAILED", message);
    }
}
