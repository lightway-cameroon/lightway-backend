package cm.lightway.auth.session.infrastructure.services.security;

import cm.lightway.auth.session.application.gateways.PublicKeyDirectory;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.JwtProperties;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.Map;

@Component
public class KeyProvider implements PublicKeyDirectory {

    private static final Logger log = LoggerFactory.getLogger(KeyProvider.class);

    private final RSAKey rsaKey;
    private final JWKSet publicJwkSet;

    public KeyProvider(AuthProperties properties) {
        JwtProperties jwt = properties.jwt();
        String keyId = (jwt.keyId() == null || jwt.keyId().isBlank()) ? "lightway-auth-v1" : jwt.keyId().trim();
        this.rsaKey = loadOrGenerate(jwt, keyId);
        this.publicJwkSet = new JWKSet(this.rsaKey.toPublicJWK());
    }

    public RSAKey signingKey() {
        return rsaKey;
    }

    public String keyId() {
        return rsaKey.getKeyID();
    }

    @Override
    public Map<String, Object> jwkSet() {
        return publicJwkSet.toJSONObject();
    }

    private static RSAKey loadOrGenerate(JwtProperties jwt, String keyId) {
        if (jwt.privateKeyFile() == null || jwt.privateKeyFile().isBlank()) {
            if (jwt.requireExplicitKey()) {
                throw new IllegalStateException("La clé privée JWT (APP_JWT_PRIVATE_KEY_FILE) est obligatoire");
            }
            log.warn("Aucune clé privée JWT configurée ; génération d'une paire RSA éphémère de développement");
            return generateEphemeral(keyId);
        }
        return loadFromPem(Path.of(jwt.privateKeyFile()), keyId);
    }

    private static RSAKey loadFromPem(Path path, String keyId) {
        try {
            String pem = Files.readString(path, StandardCharsets.UTF_8);
            String base64 = pem
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");
            byte[] der = Base64.getDecoder().decode(base64);
            KeyFactory factory = KeyFactory.getInstance("RSA");
            RSAPrivateCrtKey privateKey = (RSAPrivateCrtKey) factory.generatePrivate(new PKCS8EncodedKeySpec(der));
            RSAPublicKey publicKey = (RSAPublicKey) factory.generatePublic(
                    new RSAPublicKeySpec(privateKey.getModulus(), privateKey.getPublicExponent()));
            return new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyUse(KeyUse.SIGNATURE)
                    .algorithm(JWSAlgorithm.RS256)
                    .keyID(keyId)
                    .build();
        } catch (IOException | NoSuchAlgorithmException | InvalidKeySpecException | ClassCastException exception) {
            throw new IllegalStateException("Impossible de charger la clé privée RSA depuis " + path, exception);
        }
    }

    private static RSAKey generateEphemeral(String keyId) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair pair = generator.generateKeyPair();
            return new RSAKey.Builder((RSAPublicKey) pair.getPublic())
                    .privateKey(pair.getPrivate())
                    .keyUse(KeyUse.SIGNATURE)
                    .algorithm(JWSAlgorithm.RS256)
                    .keyID(keyId)
                    .build();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Algorithme RSA indisponible", exception);
        }
    }
}
