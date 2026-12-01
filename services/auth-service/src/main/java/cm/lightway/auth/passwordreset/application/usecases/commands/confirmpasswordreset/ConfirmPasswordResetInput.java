package cm.lightway.auth.passwordreset.application.usecases.commands.confirmpasswordreset;

public record ConfirmPasswordResetInput(
        String token,
        String newPassword,
        String correlationId,
        String ipAddress
) {
}
