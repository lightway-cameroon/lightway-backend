package cm.lightway.auth.session.application.usecases.commands.login;

public record LoginInput(
        String email,
        String password,
        String correlationId,
        String ipAddress
) {
}
