package cm.lightway.gateway.auth;

public final class AuthModels {
    private AuthModels() {}

    public record Tokens(
        String accessToken,
        String refreshToken,
        int expiresIn) {}

    public record RegisterInput(
        String email,
        String name,
        String phone,
        String password) {}

    public record LoginInput(
        String email,
        String password) {}

    public record RequestPasswordResetInput(
        String email) {}

    public record ResetPasswordInput(
        String token,
        String newPassword) {}
}
