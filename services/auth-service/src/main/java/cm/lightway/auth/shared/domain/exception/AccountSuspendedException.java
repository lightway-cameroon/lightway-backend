package cm.lightway.auth.shared.domain.exception;

public class AccountSuspendedException extends DomainException {

    public AccountSuspendedException() {
        super("ACCOUNT_SUSPENDED", "Ce compte est suspendu ou inactif");
    }
}
