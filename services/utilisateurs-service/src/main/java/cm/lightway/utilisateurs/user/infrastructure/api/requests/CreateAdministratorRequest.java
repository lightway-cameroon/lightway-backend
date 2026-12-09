package cm.lightway.utilisateurs.user.infrastructure.api.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAdministratorRequest(
        @NotBlank(message = "L'e-mail est obligatoire")
        @Email(message = "L'e-mail est invalide")
        @Size(max = 254, message = "L'e-mail dépasse 254 caractères")
        String email,
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 120, message = "Le nom dépasse 120 caractères")
        String name,
        @Size(max = 20, message = "Le téléphone dépasse 20 caractères")
        String phone,
        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 10, max = 128, message = "Le mot de passe doit contenir entre 10 et 128 caractères")
        String password
) {
}
