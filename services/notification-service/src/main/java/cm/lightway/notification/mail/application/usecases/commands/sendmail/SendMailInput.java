package cm.lightway.notification.mail.application.usecases.commands.sendmail;

import java.util.Map;

public record SendMailInput(
        String to,
        String recipientName,
        String subject,
        String textBody,
        String htmlBody,
        String template,
        Map<String, String> variables
) {
}
