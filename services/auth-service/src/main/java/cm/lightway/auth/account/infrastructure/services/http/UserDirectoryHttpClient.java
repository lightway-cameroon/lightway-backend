package cm.lightway.auth.account.infrastructure.services.http;

import cm.lightway.auth.account.application.gateways.UserDirectory;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.exceptions.EmailAlreadyUsedException;
import cm.lightway.auth.account.domain.exceptions.UserDirectoryUnavailableException;
import cm.lightway.auth.shared.domain.exception.DomainValidationException;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import cm.lightway.auth.shared.infrastructure.web.CorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class UserDirectoryHttpClient implements UserDirectory {

    private static final Logger log = LoggerFactory.getLogger(UserDirectoryHttpClient.class);
    private static final String INTERNAL_TOKEN_HEADER = "X-Internal-Token";
    private static final int CIRCUIT_FAILURE_THRESHOLD = 5;
    private static final Duration CIRCUIT_OPEN_DURATION = Duration.ofSeconds(30);

    private final RestClient restClient;
    private final String internalToken;
    private final Clock clock;
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private final AtomicReference<Instant> circuitOpenUntil = new AtomicReference<>(null);

    public UserDirectoryHttpClient(AuthProperties properties, Clock clock) {
        int timeoutMs = Math.max(500, properties.usersTimeoutMs());
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(timeoutMs))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(timeoutMs));
        this.restClient = RestClient.builder()
                .baseUrl(properties.usersBaseUrl())
                .requestFactory(requestFactory)
                .build();
        this.internalToken = properties.internalToken();
        this.clock = clock;
    }

    @Override
    public CreatedUser createUser(
            String email,
            String name,
            String phone,
            Role role,
            String correlationId,
            String ipAddress
    ) {
        ensureCircuitClosed();
        try {
            RestClient.RequestBodySpec spec = restClient.post()
                    .uri("/internal/users")
                    .header(INTERNAL_TOKEN_HEADER, internalToken);
            if (correlationId != null && !correlationId.isBlank()) {
                spec = spec.header(CorrelationIdFilter.HEADER, correlationId);
            }
            if (ipAddress != null && !ipAddress.isBlank()) {
                spec = spec.header("X-Forwarded-For", ipAddress);
            }

            CreateUserPayload payload = new CreateUserPayload(email, name, phone, role);
            System.out.println("before adding");
            InternalUserResponse response = spec.body(payload).retrieve().body(InternalUserResponse.class);
            System.out.println("after adding");
            if (response == null || response.id() == null) {
                throw new UserDirectoryUnavailableException("Réponse vide du service Utilisateurs");
            }
            resetCircuit();
            Role createdRole = response.role() == null ? role : Role.valueOf(response.role());
            return new CreatedUser(response.id(), response.email(), createdRole, response.status());
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == HttpStatus.CONFLICT.value()) {
                resetCircuit();
                throw new EmailAlreadyUsedException();
            }
            if (exception.getStatusCode().is4xxClientError()) {
                log.warn("Utilisateurs a répondu {} : {}", exception.getStatusCode(), exception.getResponseBodyAsString());
                resetCircuit();
                throw new DomainValidationException("Données de profil invalides");
            }
            tripCircuitOnFailure();
            log.error("Échec de création de profil auprès du service Utilisateurs ({})", exception.getStatusCode());
            throw new UserDirectoryUnavailableException("Le service Utilisateurs est momentanément indisponible");
        } catch (RestClientException exception) {
            tripCircuitOnFailure();
            log.error("Service Utilisateurs injoignable lors de l'inscription", exception);
            throw new UserDirectoryUnavailableException("Le service Utilisateurs est momentanément indisponible");
        }
    }

    @Override
    public void deleteUser(UUID userId, String correlationId) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                RestClient.RequestHeadersSpec<?> spec = restClient.delete()
                        .uri("/internal/users/{id}", userId)
                        .header(INTERNAL_TOKEN_HEADER, internalToken);
                if (correlationId != null && !correlationId.isBlank()) {
                    spec = spec.header(CorrelationIdFilter.HEADER, correlationId);
                }
                spec.retrieve().toBodilessEntity();
                return;
            } catch (RestClientResponseException exception) {
                if (exception.getStatusCode().is4xxClientError()) {
                    return;
                }
                log.warn("Échec de compensation pour l'utilisateur {} (tentative {})", userId, attempt + 1);
            } catch (RestClientException exception) {
                log.warn("Compensation impossible pour l'utilisateur {} (tentative {})", userId, attempt + 1);
            }
        }
    }

    private void ensureCircuitClosed() {
        Instant openUntil = circuitOpenUntil.get();
        if (openUntil != null && openUntil.isAfter(clock.instant())) {
            throw new UserDirectoryUnavailableException("Le service Utilisateurs est momentanément indisponible");
        }
    }

    private void resetCircuit() {
        consecutiveFailures.set(0);
        circuitOpenUntil.set(null);
    }

    private void tripCircuitOnFailure() {
        if (consecutiveFailures.incrementAndGet() >= CIRCUIT_FAILURE_THRESHOLD) {
            circuitOpenUntil.set(clock.instant().plus(CIRCUIT_OPEN_DURATION));
        }
    }

    @Override
    public void assignRole(UUID userId, Role role, String correlationId) {
        try {
            RestClient.RequestBodySpec spec = restClient.patch()
                    .uri("/internal/users/{id}/role", userId)
                    .header(INTERNAL_TOKEN_HEADER, internalToken);
            if (correlationId != null && !correlationId.isBlank()) {
                spec = spec.header(CorrelationIdFilter.HEADER, correlationId);
            }
            spec.body(new AssignRolePayload(role)).retrieve().toBodilessEntity();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().is4xxClientError()) {
                throw new DomainValidationException("Promotion de rôle refusée par le service Utilisateurs");
            }
            throw new UserDirectoryUnavailableException("Le service Utilisateurs est momentanément indisponible");
        } catch (RestClientException exception) {
            throw new UserDirectoryUnavailableException("Le service Utilisateurs est momentanément indisponible");
        }
    }

    private record CreateUserPayload(String email, String name, String phone, Role role) {
    }

    private record AssignRolePayload(Role role) {
    }

    private record InternalUserResponse(UUID id, String email, String name, String phone, String role, String status) {
    }
}
