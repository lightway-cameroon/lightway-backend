package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;

@Component
public final class OverpassClient {

    private static final String USER_AGENT = "LightWay-Navigation";
    private static final String DEFAULT_URL = "https://overpass-api.de/api/interpreter";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(25);
    private static final int MAX_ATTEMPTS = 3;

    private final RestClient restClient;
    private final OverpassCircuitBreaker circuitBreaker;
    private final String url;

    OverpassClient(
            Clock clock,
            @Value("${navigation.overpass.url:" + DEFAULT_URL + "}") String url) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(REQUEST_TIMEOUT);
        requestFactory.setReadTimeout(REQUEST_TIMEOUT);

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.USER_AGENT, USER_AGENT)
                .build();
        this.circuitBreaker = new OverpassCircuitBreaker(clock);
        this.url = url;
    }

    <T> T execute(String query, ResponseParser<T> parser) {
        if (!circuitBreaker.isCallPermitted()) {
            throw new OverpassRequestFailedException("Le service Overpass est temporairement indisponible", null);
        }

        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            try {
                String response = restClient.post()
                        .uri(url)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .body("data=" + URLEncoder.encode(query, StandardCharsets.UTF_8))
                        .retrieve()
                        .body(String.class);
                T result = parser.parse(response);
                circuitBreaker.recordSuccess();
                return result;
            } catch (Exception exception) {
                if (attempt == MAX_ATTEMPTS - 1) {
                    circuitBreaker.recordFailure();
                    throw new OverpassRequestFailedException("Échec de la requête Overpass", exception);
                }
                try {
                    Thread.sleep(500L * (attempt + 1));
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    circuitBreaker.recordFailure();
                    throw new OverpassRequestFailedException("Échec de la requête Overpass", interruptedException);
                }
            }
        }

        throw new OverpassRequestFailedException("Échec de la requête Overpass", null);
    }

    @FunctionalInterface
    interface ResponseParser<T> {
        T parse(String response) throws Exception;
    }
}