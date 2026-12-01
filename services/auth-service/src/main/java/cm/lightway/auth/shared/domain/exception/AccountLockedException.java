package cm.lightway.auth.shared.domain.exception;

public class AccountLockedException extends DomainException {

    public AccountLockedException() {
        super("ACCOUNT_LOCKED", "Compte temporairement verrouillé après trop de tentatives");
    }
}
