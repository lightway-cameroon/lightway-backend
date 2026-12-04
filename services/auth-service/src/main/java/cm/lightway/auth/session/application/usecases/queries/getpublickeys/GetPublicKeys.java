package cm.lightway.auth.session.application.usecases.queries.getpublickeys;

import cm.lightway.auth.session.application.gateways.PublicKeyDirectory;

public class GetPublicKeys {

    private final PublicKeyDirectory publicKeys;

    public GetPublicKeys(PublicKeyDirectory publicKeys) {
        this.publicKeys = publicKeys;
    }

    public GetPublicKeysOutput execute() {
        return new GetPublicKeysOutput(publicKeys.jwkSet());
    }
}
