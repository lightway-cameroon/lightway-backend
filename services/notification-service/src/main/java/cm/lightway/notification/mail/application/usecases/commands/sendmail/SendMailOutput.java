package cm.lightway.notification.mail.application.usecases.commands.sendmail;

import cm.lightway.notification.mail.domain.enums.MailDeliveryStatus;

import java.time.Instant;
import java.util.UUID;

public record SendMailOutput(
        UUID messageId,
        String to,
        MailDeliveryStatus status,
        Instant sentAt
) {
}
