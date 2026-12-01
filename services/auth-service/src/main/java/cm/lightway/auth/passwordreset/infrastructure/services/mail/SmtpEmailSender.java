package cm.lightway.auth.passwordreset.infrastructure.services.mail;

import cm.lightway.auth.passwordreset.application.gateways.EmailSender;
import cm.lightway.auth.shared.domain.security.Sha256;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.MailProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Component
public class SmtpEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailSender.class);
    private static final DateTimeFormatter UTC_FORMAT = DateTimeFormatter.ISO_INSTANT.withZone(ZoneOffset.UTC);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final MailProperties mailProperties;

    public SmtpEmailSender(ObjectProvider<JavaMailSender> mailSenderProvider, AuthProperties properties) {
        this.mailSenderProvider = mailSenderProvider;
        this.mailProperties = properties.mail();
    }

    @Override
    public void sendPasswordReset(String toEmail, String resetToken, Instant expiresAt) {
        if (mailProperties == null || !mailProperties.enabled()) {
            log.info("Envoi SMTP désactivé ; réinitialisation préparée pour {}", Sha256.hashNormalizedEmail(toEmail));
            return;
        }
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null) {
            log.warn("JavaMailSender indisponible ; e-mail de réinitialisation non envoyé");
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailProperties.from());
        message.setTo(toEmail);
        message.setSubject("LightWay Cameroon — Réinitialisation de mot de passe / Password reset");
        message.setText(buildBody(resetToken, expiresAt));
        try {
            sender.send(message);
        } catch (MailException exception) {
            log.error("Échec d'envoi SMTP pour {}", Sha256.hashNormalizedEmail(toEmail), exception);
        }
    }

    private String buildBody(String resetToken, Instant expiresAt) {
        String baseUrl = mailProperties.resetBaseUrl();
        String link = (baseUrl != null && !baseUrl.isBlank())
                ? baseUrl + (baseUrl.contains("?") ? "&" : "?") + "token=" + resetToken
                : resetToken;
        String expiration = UTC_FORMAT.format(expiresAt);

        return """
                Bonjour,

                Vous avez demandé la réinitialisation de votre mot de passe LightWay Cameroon.
                Utilisez le lien ou le jeton ci-dessous (valable 30 minutes, jusqu'au %s UTC) :
                %s

                Si vous n'êtes pas à l'origine de cette demande, ignorez cet e-mail.

                ---

                Hello,

                You requested a password reset for your LightWay Cameroon account.
                Use the link or token below (valid for 30 minutes, until %s UTC):
                %s

                If you did not request this, please ignore this email.
                """.formatted(expiration, link, expiration, link);
    }
}
