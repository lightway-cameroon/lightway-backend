package cm.lightway.auth.session.application.gateways;

import java.util.Map;

public interface PublicKeyDirectory {

    Map<String, Object> jwkSet();
}
