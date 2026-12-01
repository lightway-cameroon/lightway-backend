package cm.lightway.auth.passwordreset.application.usecases.commands.requestpasswordreset;

public record RequestPasswordResetInput(
        String email,
        String correlationId,
        String ipAddress
) {
}
