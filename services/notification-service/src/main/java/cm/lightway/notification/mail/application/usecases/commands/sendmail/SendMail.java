package cm.lightway.notification.mail.application.usecases.commands.sendmail;

import cm.lightway.notification.mail.application.gateways.MailSender;
import cm.lightway.notification.mail.application.gateways.MailTemplateRepository;
import cm.lightway.notification.mail.domain.entities.MailMessage;
import cm.lightway.notification.mail.domain.enums.MailDeliveryStatus;
import cm.lightway.notification.mail.domain.exceptions.MailTemplateNotFoundException;
import cm.lightway.notification.mail.domain.services.MailPersonalizer;
import cm.lightway.notification.mail.domain.valueobjects.MailTemplate;
import cm.lightway.notification.shared.domain.valueobjects.Email;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class SendMail {

    private final MailSender mailSender;
    private final MailTemplateRepository templateRepository;
    private final Clock clock;

    public SendMail(MailSender mailSender, MailTemplateRepository templateRepository, Clock clock) {
        this.mailSender = mailSender;
        this.templateRepository = templateRepository;
        this.clock = clock;
    }

    public SendMailOutput execute(SendMailInput input) {
        Email recipient = Email.of(input.to());
        Map<String, String> variables = buildVariables(recipient, input.recipientName(), input.variables());

        String rawSubject = input.subject();
        String rawText = input.textBody();
        String rawHtml = input.htmlBody();

        if (input.template() != null && !input.template().isBlank()) {
            String templateName = input.template().trim();
            MailTemplate template = templateRepository.findByName(templateName)
                    .orElseThrow(() -> new MailTemplateNotFoundException(templateName));
            if (rawSubject == null || rawSubject.isBlank()) {
                rawSubject = template.defaultSubject();
            }
            if (rawText == null || rawText.isBlank()) {
                rawText = template.textContent();
            }
            if (rawHtml == null || rawHtml.isBlank()) {
                rawHtml = template.htmlContent();
            }
        }

        String subject = MailPersonalizer.renderText(rawSubject, variables);
        String textBody = MailPersonalizer.renderText(rawText, variables);
        String htmlBody = MailPersonalizer.renderHtml(rawHtml, variables);

        UUID messageId = UUID.randomUUID();
        MailMessage message = new MailMessage(messageId, recipient, subject, textBody, htmlBody);
        MailDeliveryStatus status = mailSender.send(message);

        return new SendMailOutput(messageId, recipient.value(), status, clock.instant());
    }

    private static Map<String, String> buildVariables(
            Email recipient,
            String recipientName,
            Map<String, String> providedVariables
    ) {
        Map<String, String> merged = new LinkedHashMap<>();
        merged.put("email", recipient.value());
        if (recipientName != null && !recipientName.isBlank()) {
            merged.put("name", recipientName.trim());
        }
        if (providedVariables != null) {
            providedVariables.forEach((key, value) -> {
                if (key != null && !key.isBlank() && value != null) {
                    merged.put(key.trim(), value);
                }
            });
        }
        return merged;
    }
}
