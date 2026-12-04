package cm.lightway.auth.session.application.usecases.queries.getpublickeys;

import java.util.Map;

public record GetPublicKeysOutput(Map<String, Object> jwkSet) {
}
