package cm.lightway.auth.session.application.usecases.commands.login;

import cm.lightway.auth.shared.application.IssuedTokens;

public record LoginOutput(IssuedTokens tokens) {
}
