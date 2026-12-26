package cm.lightway.navigation_service.shared.domain.exception;

public class InvalidPointException extends DomainException {

    public static final String CODE = "INVALID_POINT";

    public InvalidPointException(String message) {
        super(CODE, message);
    }
}
