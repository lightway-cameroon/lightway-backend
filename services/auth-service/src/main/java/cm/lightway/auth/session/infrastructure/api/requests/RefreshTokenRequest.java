package cm.lightway.auth.session.infrastructure.api.requests;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank(message = "Le jeton de renouvellement est obligatoire")
        String refreshToken
) {
}
