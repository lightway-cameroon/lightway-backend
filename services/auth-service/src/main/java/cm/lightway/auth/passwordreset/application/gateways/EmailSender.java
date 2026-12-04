package cm.lightway.auth.passwordreset.application.gateways;

import java.time.Instant;

public interface EmailSender {

    void sendPasswordReset(String toEmail, String resetToken, Instant expiresAt);
}
