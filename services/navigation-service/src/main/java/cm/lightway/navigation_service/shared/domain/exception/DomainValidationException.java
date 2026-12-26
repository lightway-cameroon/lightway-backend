package cm.lightway.navigation_service.shared.domain.exception;

public class DomainValidationException extends DomainException {

    public static final String CODE = "VALIDATION_FAILED";

    public DomainValidationException(String message) {
        super(CODE, message);
    }
}
