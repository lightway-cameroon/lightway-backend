package cm.lightway.notification.mail.application.usecases.commands.sendwelcomeemail;

import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMail;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMailInput;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMailOutput;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class SendWelcomeEmail {

    public static final String TEMPLATE_NAME = "welcome";
    private static final String ACTIVE_STATUS = "ACTIF";

    private final SendMail sendMail;

    public SendWelcomeEmail(SendMail sendMail) {
        this.sendMail = sendMail;
    }

    public Optional<SendMailOutput> execute(SendWelcomeEmailInput input) {
        if (input.status() != null && !ACTIVE_STATUS.equalsIgnoreCase(input.status().trim())) {
            return Optional.empty();
        }
        String displayName = resolveDisplayName(input.name(), input.email());
        String roleLabel = resolveRoleLabel(input.role());

        Map<String, String> variables = new LinkedHashMap<>();
        variables.put("name", displayName);
        variables.put("role", roleLabel);
        if (input.userId() != null) {
            variables.put("userId", input.userId().toString());
        }

        SendMailOutput output = sendMail.execute(new SendMailInput(
                input.email(),
                displayName,
                null,
                null,
                null,
                TEMPLATE_NAME,
                variables
        ));
        return Optional.of(output);
    }

    private static String resolveDisplayName(String name, String email) {
        if (name != null && !name.isBlank()) {
            return name.trim();
        }
        if (email != null) {
            int atIndex = email.indexOf('@');
            if (atIndex > 0) {
                return email.substring(0, atIndex).trim();
            }
        }
        return "Utilisateur";
    }

    private static String resolveRoleLabel(String role) {
        if (role == null || role.isBlank()) {
            return "CONDUCTEUR";
        }
        return role.trim().toUpperCase(Locale.ROOT);
    }
}
