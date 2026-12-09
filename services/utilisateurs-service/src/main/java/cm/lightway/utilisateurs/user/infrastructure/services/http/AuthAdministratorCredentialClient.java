package cm.lightway.utilisateurs.user.infrastructure.services.http;

import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;
import cm.lightway.utilisateurs.shared.infrastructure.web.CorrelationIdFilter;
import cm.lightway.utilisateurs.user.application.gateways.AdministratorCredentialGateway;
import cm.lightway.utilisateurs.user.domain.exceptions.AdministratorProvisioningException;
import cm.lightway.utilisateurs.user.domain.exceptions.EmailAlreadyUsedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.UUID;

@Component
public class AuthAdministratorCredentialClient implements AdministratorCredentialGateway {

    private static final String INTERNAL_TOKEN_HEADER = "X-Internal-Token";

    private final RestClient restClient;
    private final String internalToken;

    public AuthAdministratorCredentialClient(
            @Value("${app.auth-base-url}") String authBaseUrl,
            @Value("${app.auth-timeout-ms:3000}") int timeoutMs,
            @Value("${app.internal-token}") String internalToken
    ) {
        int boundedTimeout = Math.max(500, timeoutMs);
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(boundedTimeout))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(boundedTimeout));
        this.restClient = RestClient.builder()
                .baseUrl(authBaseUrl)
                .requestFactory(requestFactory)
                .build();
        this.internalToken = internalToken;
    }

    @Override
    public void create(UUID userId, String email, String password, String correlationId) {
        try {
            RestClient.RequestBodySpec spec = restClient.post()
                    .uri("/internal/credentials")
                    .header(INTERNAL_TOKEN_HEADER, internalToken);
            if (correlationId != null && !correlationId.isBlank()) {
                spec = spec.header(CorrelationIdFilter.HEADER, correlationId);
            }
            spec.body(new CreateCredentialPayload(userId, email, password, "ADMINISTRATEUR"))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            int status = exception.getStatusCode().value();
            if (status == HttpStatus.CONFLICT.value()) {
                throw new EmailAlreadyUsedException();
            }
            if (exception.getStatusCode().is4xxClientError()) {
                throw new DomainValidationException("Le mot de passe ne respecte pas la politique");
            }
            throw new AdministratorProvisioningException();
        } catch (RestClientException exception) {
            throw new AdministratorProvisioningException();
        }
    }

    private record CreateCredentialPayload(UUID userId, String email, String password, String role) {
    }
}
