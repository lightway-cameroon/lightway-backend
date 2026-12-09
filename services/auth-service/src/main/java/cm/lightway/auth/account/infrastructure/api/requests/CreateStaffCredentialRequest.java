package cm.lightway.auth.account.infrastructure.api.requests;

import cm.lightway.auth.account.domain.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateStaffCredentialRequest(
        @NotNull UUID userId,
        @NotBlank @Email String email,
        @NotBlank String password,
        @NotNull Role role
) {
}
