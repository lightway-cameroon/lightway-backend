package cm.lightway.utilisateurs.audit.application;

public final class AuditActions {

    public static final String USER_CREATED = "USER_CREATED";
    public static final String USER_PROFILE_UPDATED = "USER_PROFILE_UPDATED";
    public static final String USER_SUSPENDED = "USER_SUSPENDED";
    public static final String USER_REACTIVATED = "USER_REACTIVATED";
    public static final String USER_DELETED = "USER_DELETED";
    public static final String CONSENT_CHANGED = "CONSENT_CHANGED";
    public static final String AUTH_LOGIN_SUCCEEDED = "AUTH_LOGIN_SUCCEEDED";
    public static final String AUTH_LOGIN_FAILED = "AUTH_LOGIN_FAILED";
    public static final String AUTH_PASSWORD_RESET_REQUESTED = "AUTH_PASSWORD_RESET_REQUESTED";
    public static final String AUTH_PASSWORD_CHANGED = "AUTH_PASSWORD_CHANGED";

    public static final String TARGET_USER = "USER";
    public static final String TARGET_CONSENT = "CONSENT";
    public static final String TARGET_CREDENTIAL = "CREDENTIAL";

    private AuditActions() {
    }
}
