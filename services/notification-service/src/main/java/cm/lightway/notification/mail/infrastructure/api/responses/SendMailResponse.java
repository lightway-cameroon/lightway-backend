package cm.lightway.notification.mail.infrastructure.api.responses;

import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMailOutput;

import java.time.Instant;
import java.util.UUID;

public record SendMailResponse(
        UUID messageId,
        String to,
        String status,
        Instant sentAt
) {
    public static SendMailResponse from(SendMailOutput output) {
        return new SendMailResponse(
                output.messageId(),
                output.to(),
                output.status().name(),
                output.sentAt()
        );
    }
}
