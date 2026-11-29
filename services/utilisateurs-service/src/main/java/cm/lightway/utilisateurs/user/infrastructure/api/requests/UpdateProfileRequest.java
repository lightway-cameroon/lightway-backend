package cm.lightway.utilisateurs.user.infrastructure.api.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 120, message = "Le nom dépasse 120 caractères")
        String name,
        @Size(max = 20, message = "Le téléphone dépasse 20 caractères")
        String phone
) {
}
