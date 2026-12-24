package cm.lightway.notification.mail.application.usecases.commands.sendwelcomeemail;

import java.util.UUID;

public record SendWelcomeEmailInput(
        UUID userId,
        String email,
        String name,
        String role,
        String status
) {
}
