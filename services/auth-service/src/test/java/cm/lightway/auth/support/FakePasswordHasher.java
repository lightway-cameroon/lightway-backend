package cm.lightway.auth.support;

import cm.lightway.auth.shared.application.PasswordHasher;

public class FakePasswordHasher implements PasswordHasher {

    @Override
    public String hash(String rawPassword) {
        return "hash:" + rawPassword;
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        return ("hash:" + rawPassword).equals(encodedPassword);
    }
}
