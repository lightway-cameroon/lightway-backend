package cm.lightway.notification.mail.infrastructure.services.mail;

import cm.lightway.notification.mail.application.gateways.MailTemplateRepository;
import cm.lightway.notification.mail.domain.valueobjects.MailTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Component
public class ResourceMailTemplateRepository implements MailTemplateRepository {

    private static final Pattern SAFE_NAME = Pattern.compile("^[a-zA-Z0-9_-]{1,64}$");
    private static final String BASE_PATH = "templates/mail/";
    private static final Map<String, String> DEFAULT_SUBJECTS = Map.of(
            "welcome", "Bienvenue sur LightWay Cameroon / Welcome to LightWay Cameroon"
    );

    @Override
    public Optional<MailTemplate> findByName(String templateName) {
        if (templateName == null || !SAFE_NAME.matcher(templateName).matches()) {
            return Optional.empty();
        }
        String textContent = readIfExists(BASE_PATH + templateName + ".txt");
        String htmlContent = readIfExists(BASE_PATH + templateName + ".html");
        if (textContent == null && htmlContent == null) {
            return Optional.empty();
        }
        String defaultSubject = DEFAULT_SUBJECTS.getOrDefault(templateName, "Notification LightWay Cameroon");
        return Optional.of(new MailTemplate(templateName, defaultSubject, textContent, htmlContent));
    }

    private static String readIfExists(String path) {
        Resource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            return null;
        }
        try {
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException("Impossible de lire le modèle d'e-mail " + path, exception);
        }
    }
}
