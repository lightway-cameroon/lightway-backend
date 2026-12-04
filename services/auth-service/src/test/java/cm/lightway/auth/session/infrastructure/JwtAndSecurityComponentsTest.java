package cm.lightway.auth.session.infrastructure;

import cm.lightway.auth.session.application.usecases.queries.getpublickeys.GetPublicKeys;
import cm.lightway.auth.session.infrastructure.services.security.JwtTokenIssuer;
import cm.lightway.auth.session.infrastructure.services.security.KeyProvider;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.BootstrapProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.JwtProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.MailProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.RabbitProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.RateLimitProperties;
import cm.lightway.auth.shared.infrastructure.security.BcryptPasswordHasher;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAndSecurityComponentsTest {

    @Test
    void signsJwtWithRs256AndVerifiesViaJwks() throws Exception {
        AuthProperties props = new AuthProperties(
                "internal-secret",
                "http://localhost:8082",
                2000,
                new JwtProperties("lightway-auth", "lightway-api", 900, "", "test-kid-1", false),
                new RateLimitProperties(true, 10, 60),
                new BootstrapProperties("", "", ""),
                new MailProperties(false, "no-reply@lightway.cm", ""),
                new RabbitProperties("lightway.events")
        );
        KeyProvider keyProvider = new KeyProvider(props);
        JwtTokenIssuer issuer = new JwtTokenIssuer(keyProvider, props);
        GetPublicKeys getPublicKeys = new GetPublicKeys(keyProvider);

        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        String token = issuer.signAccessToken(userId, "CONDUCTEUR", now, now.plusSeconds(900));

        Map<String, Object> jwksJson = getPublicKeys.execute().jwkSet();
        JWKSet parsedSet = JWKSet.parse(jwksJson);
        ConfigurableJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
        processor.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, new ImmutableJWKSet<>(parsedSet)));
        NimbusJwtDecoder decoder = new NimbusJwtDecoder(processor);
        OAuth2TokenValidator<Jwt> audience = jwt -> jwt.getAudience() != null && jwt.getAudience().contains("lightway-api")
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Audience invalide", null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer("lightway-auth"), audience));

        Jwt decoded = decoder.decode(token);
        assertEquals(userId.toString(), decoded.getSubject());
        assertEquals("CONDUCTEUR", decoded.getClaimAsString("role"));
        assertEquals("lightway-auth", decoded.getClaimAsString("iss"));
        assertEquals(List.of("lightway-api"), decoded.getAudience());
        assertEquals("test-kid-1", decoded.getHeaders().get("kid"));
    }

    @Test
    void hashesAndMatchesPasswordsWithBcryptCost12() {
        BcryptPasswordHasher hasher = new BcryptPasswordHasher();
        String encoded = hasher.hash("SecuriteRoutiere2026!");

        assertTrue(encoded.startsWith("$2a$12$") || encoded.startsWith("$2b$12$"));
        assertTrue(hasher.matches("SecuriteRoutiere2026!", encoded));
        assertFalse(hasher.matches("AutreMotDePasse2026!", encoded));
    }
}
