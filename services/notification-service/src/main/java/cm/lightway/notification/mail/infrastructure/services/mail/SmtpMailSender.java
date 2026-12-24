package cm.lightway.notification.mail.infrastructure.services.mail;

import cm.lightway.notification.mail.application.gateways.MailSender;
import cm.lightway.notification.mail.domain.entities.MailMessage;
import cm.lightway.notification.mail.domain.enums.MailDeliveryStatus;
import cm.lightway.notification.mail.domain.exceptions.MailDeliveryException;
import cm.lightway.notification.shared.domain.security.Sha256;
import cm.lightway.notification.shared.infrastructure.configuration.NotificationProperties;
import cm.lightway.notification.shared.infrastructure.configuration.NotificationProperties.MailProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

@Component
public class SmtpMailSender implements MailSender {

    private static final Logger log = LoggerFactory.getLogger(SmtpMailSender.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final MailProperties mailProperties;

    public SmtpMailSender(ObjectProvider<JavaMailSender> mailSenderProvider, NotificationProperties properties) {
        this.mailSenderProvider = mailSenderProvider;
        this.mailProperties = properties.mail();
    }

    @Override
    public MailDeliveryStatus send(MailMessage message) {
        String recipientHash = Sha256.hashNormalizedEmail(message.recipient().value());
        if (mailProperties == null || !mailProperties.enabled()) {
            log.info("Envoi SMTP désactivé ; e-mail {} préparé pour {} (sujet: {})",
                    message.messageId(), recipientHash, message.subject());
            return MailDeliveryStatus.LOGGED_DISABLED;
        }
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null) {
            throw new MailDeliveryException("JavaMailSender indisponible pour l'envoi d'e-mail");
        }
        try {
            MimeMessage mimeMessage = sender.createMimeMessage();
            boolean multipart = message.textBody() != null && message.htmlBody() != null;
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, multipart, StandardCharsets.UTF_8.name());

            applyFrom(helper);
            helper.setTo(message.recipient().value());
            helper.setSubject(message.subject());
            if (multipart) {
                helper.setText(message.textBody(), message.htmlBody());
            } else if (message.htmlBody() != null) {
                helper.setText(message.htmlBody(), true);
            } else {
                helper.setText(message.textBody(), false);
            }

            sender.send(mimeMessage);
            log.info("E-mail {} envoyé à {}", message.messageId(), recipientHash);
            return MailDeliveryStatus.SENT;
        } catch (MailException | MessagingException | UnsupportedEncodingException exception) {
            log.error("Échec d'envoi SMTP {} pour {}", message.messageId(), recipientHash, exception);
            throw new MailDeliveryException("Impossible d'envoyer l'e-mail via SMTP", exception);
        }
    }

    private void applyFrom(MimeMessageHelper helper) throws MessagingException, UnsupportedEncodingException {
        String from = mailProperties.from();
        String fromName = mailProperties.fromName();
        if (fromName != null && !fromName.isBlank()) {
            helper.setFrom(from, fromName);
        } else {
            helper.setFrom(from);
        }
    }
}
