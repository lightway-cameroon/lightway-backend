package cm.lightway.notification.mail.application.gateways;

import cm.lightway.notification.mail.domain.valueobjects.MailTemplate;

import java.util.Optional;

public interface MailTemplateRepository {

    Optional<MailTemplate> findByName(String templateName);
}
