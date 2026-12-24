package cm.lightway.notification.mail.domain.valueobjects;

import cm.lightway.notification.shared.domain.exception.DomainValidationException;

import java.util.Objects;

public record MailTemplate(
        String name,
        String defaultSubject,
        String textContent,
        String htmlContent
) {
    public MailTemplate {
        if (name == null || name.isBlank()) {
            throw new DomainValidationException("Le nom du modèle d'e-mail est obligatoire");
        }
        if (defaultSubject == null || defaultSubject.isBlank()) {
            throw new DomainValidationException("Le sujet par défaut du modèle est obligatoire");
        }
        if ((textContent == null || textContent.isBlank()) && (htmlContent == null || htmlContent.isBlank())) {
            throw new DomainValidationException("Le modèle d'e-mail doit contenir un corps texte ou HTML");
        }
        Objects.requireNonNull(name);
    }
}
