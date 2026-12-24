package cm.lightway.notification.mail.domain.exceptions;

import cm.lightway.notification.shared.domain.exception.DomainException;

public class MailDeliveryException extends DomainException {

    public MailDeliveryException(String message, Throwable cause) {
        super("MAIL_DELIVERY_FAILED", message, cause);
    }

    public MailDeliveryException(String message) {
        super("MAIL_DELIVERY_FAILED", message);
    }
}
