package cm.lightway.auth.session.infrastructure.services.security;

import cm.lightway.auth.session.application.gateways.JwtSigner;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class JwtTokenIssuer implements JwtSigner {

    private static final int DEFAULT_TTL_SECONDS = 900;

    private final JwtEncoder encoder;
    private final KeyProvider keyProvider;
    private final String issuer;
    private final String audience;
    private final int accessTokenTtlSeconds;

    public JwtTokenIssuer(KeyProvider keyProvider, AuthProperties properties) {
        this.keyProvider = keyProvider;
        this.encoder = new NimbusJwtEncoder(new ImmutableJWKSet<SecurityContext>(new JWKSet(keyProvider.signingKey())));
        this.issuer = properties.jwt().issuer();
        this.audience = properties.jwt().audience();
        int configuredTtl = properties.jwt().accessTokenTtlSeconds();
        this.accessTokenTtlSeconds = configuredTtl > 0 ? configuredTtl : DEFAULT_TTL_SECONDS;
    }

    @Override
    public String signAccessToken(UUID userId, String role, Instant issuedAt, Instant expiresAt) {
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256)
                .keyId(keyProvider.keyId())
                .build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(userId.toString())
                .id(UUID.randomUUID().toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("role", role)
                .build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Override
    public int accessTokenTtlSeconds() {
        return accessTokenTtlSeconds;
    }
}
