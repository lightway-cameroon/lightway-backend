package cm.lightway.auth.shared.infrastructure.api;

public record TokensResponse(
        String accessToken,
        String refreshToken,
        int expiresIn
) {
    public static TokensResponse from(cm.lightway.auth.shared.application.IssuedTokens tokens) {
        return new TokensResponse(tokens.accessToken(), tokens.refreshToken(), tokens.expiresIn());
    }
}
