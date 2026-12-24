package cm.lightway.notification.mail.application.gateways;

import cm.lightway.notification.mail.domain.entities.MailMessage;
import cm.lightway.notification.mail.domain.enums.MailDeliveryStatus;

public interface MailSender {

    MailDeliveryStatus send(MailMessage message);
}
