package cm.lightway.notification.mail.domain.entities;

import cm.lightway.notification.shared.domain.exception.DomainValidationException;
import cm.lightway.notification.shared.domain.valueobjects.Email;

import java.util.Objects;
import java.util.UUID;

public final class MailMessage {

    private final UUID messageId;
    private final Email recipient;
    private final String subject;
    private final String textBody;
    private final String htmlBody;

    public MailMessage(UUID messageId, Email recipient, String subject, String textBody, String htmlBody) {
        this.messageId = Objects.requireNonNull(messageId, "L'identifiant du message est obligatoire");
        this.recipient = Objects.requireNonNull(recipient, "Le destinataire est obligatoire");
        if (subject == null || subject.isBlank()) {
            throw new DomainValidationException("Le sujet de l'e-mail est obligatoire");
        }
        if (subject.length() > 250) {
            throw new DomainValidationException("Le sujet de l'e-mail ne doit pas dépasser 250 caractères");
        }
        if (subject.contains("\r") || subject.contains("\n")) {
            throw new DomainValidationException("Le sujet de l'e-mail contient des caractères invalides");
        }
        String normalizedText = (textBody == null || textBody.isBlank()) ? null : textBody;
        String normalizedHtml = (htmlBody == null || htmlBody.isBlank()) ? null : htmlBody;
        if (normalizedText == null && normalizedHtml == null) {
            throw new DomainValidationException("Le corps de l'e-mail (texte ou HTML) est obligatoire");
        }
        this.subject = subject.trim();
        this.textBody = normalizedText;
        this.htmlBody = normalizedHtml;
    }

    public UUID messageId() {
        return messageId;
    }

    public Email recipient() {
        return recipient;
    }

    public String subject() {
        return subject;
    }

    public String textBody() {
        return textBody;
    }

    public String htmlBody() {
        return htmlBody;
    }
}
