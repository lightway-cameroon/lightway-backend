package cm.lightway.utilisateurs.user.infrastructure.api.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SuspendUserRequest(
        @NotBlank(message = "Le motif de suspension est obligatoire")
        @Size(max = 500, message = "Le motif de suspension dépasse 500 caractères")
        String reason
) {
}
