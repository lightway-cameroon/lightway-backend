package cm.lightway.auth.account.application.usecases.commands.register;

import cm.lightway.auth.shared.application.IssuedTokens;

import java.util.UUID;

public record RegisterOutput(
        UUID userId,
        IssuedTokens tokens
) {
}
