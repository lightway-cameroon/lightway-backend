package cm.lightway.auth.session.application.usecases.commands.refreshtoken;

import cm.lightway.auth.shared.application.IssuedTokens;

public record RefreshTokenOutput(IssuedTokens tokens) {
}
