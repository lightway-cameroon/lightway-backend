package cm.lightway.notification.mail.domain.exceptions;

import cm.lightway.notification.shared.domain.exception.DomainException;

public class MailTemplateNotFoundException extends DomainException {

    public MailTemplateNotFoundException(String templateName) {
        super("MAIL_TEMPLATE_NOT_FOUND", "Modèle d'e-mail introuvable : " + templateName);
    }
}
