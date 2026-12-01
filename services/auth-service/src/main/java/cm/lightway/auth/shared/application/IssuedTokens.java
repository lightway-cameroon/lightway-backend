package cm.lightway.auth.shared.application;

public record IssuedTokens(
        String accessToken,
        String refreshToken,
        int expiresIn
) {
}
