package cm.lightway.notification.mail.infrastructure.api.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record SendMailRequest(
        @NotBlank(message = "L'adresse e-mail du destinataire est obligatoire")
        @Email(message = "L'adresse e-mail du destinataire est invalide")
        @Size(max = 254, message = "L'adresse e-mail ne doit pas dépasser 254 caractères")
        String to,

        @Size(max = 120, message = "Le nom du destinataire ne doit pas dépasser 120 caractères")
        String recipientName,

        @Size(max = 250, message = "Le sujet ne doit pas dépasser 250 caractères")
        String subject,

        @Size(max = 50000, message = "Le corps texte est trop volumineux")
        String textBody,

        @Size(max = 100000, message = "Le corps HTML est trop volumineux")
        String htmlBody,

        @Pattern(regexp = "^[a-zA-Z0-9_-]{1,64}$", message = "Le nom du modèle est invalide")
        String template,

        Map<@NotBlank String, String> variables
) {
}
