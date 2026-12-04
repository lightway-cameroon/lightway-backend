package cm.lightway.auth.passwordreset.infrastructure.api.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "Le jeton de réinitialisation est obligatoire")
        String token,

        @NotBlank(message = "Le nouveau mot de passe est obligatoire")
        @Size(min = 10, max = 128, message = "Le mot de passe doit contenir entre 10 et 128 caractères")
        String newPassword
) {
}
