package cm.lightway.auth.session.infrastructure.api.controllers;

import cm.lightway.auth.session.application.usecases.queries.getpublickeys.GetPublicKeys;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class JwksController {

    private final GetPublicKeys getPublicKeys;

    public JwksController(GetPublicKeys getPublicKeys) {
        this.getPublicKeys = getPublicKeys;
    }

    @GetMapping(value = "/.well-known/jwks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> jwks() {
        return getPublicKeys.execute().jwkSet();
    }
}
