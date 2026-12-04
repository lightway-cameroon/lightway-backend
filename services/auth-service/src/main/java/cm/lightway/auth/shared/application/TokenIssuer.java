package cm.lightway.auth.shared.application;

import java.util.UUID;

public interface TokenIssuer {

    IssuedTokens issueFor(UUID userId, String role);
}
