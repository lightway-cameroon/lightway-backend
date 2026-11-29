package cm.lightway.utilisateurs.shared.domain.exception;

public class DomainValidationException extends DomainException {

    public static final String CODE = "VALIDATION_FAILED";

    public DomainValidationException(String message) {
        super(CODE, message);
    }
}
