package cm.lightway.utilisateurs.consent.infrastructure.api.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SetConsentRequest(
        @NotNull(message = "La décision est obligatoire")
        Boolean accepted,
        @NotBlank(message = "La version du texte légal est obligatoire")
        @Size(max = 64, message = "La version du texte légal dépasse 64 caractères")
        String textVersion
) {
}
