package cm.lightway.gateway.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import cm.lightway.gateway.common.CorrelationIdFilter;
import cm.lightway.gateway.common.UpstreamException;

@Configuration
public class RestClientsConfig {

    @Bean
    RestClient authRestClient(GatewayProperties p) {
        return build(p.authUrl(), p.timeoutMs());
    }

    @Bean
    RestClient usersRestClient(GatewayProperties p) {
        return build(p.usersUrl(), p.timeoutMs());
    }

    private RestClient build(String baseUrl, int timeoutMs) {
        HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofMillis(timeoutMs)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        return RestClient.builder()
            .baseUrl(baseUrl)
            .requestFactory(factory)
            .requestInterceptor((request, body, execution) -> {
                String id = MDC.get(CorrelationIdFilter.MDC_KEY);
                if (id != null) request.getHeaders().set(CorrelationIdFilter.HEADER, id);
                // auth-service limite les tentatives par IP (X-Forwarded-For) : sans cet en-tête,
                // tous les clients partageraient l'IP de la gateway et se bloqueraient mutuellement.
                if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                    request.getHeaders().set("X-Forwarded-For", attrs.getRequest().getRemoteAddr());
                }
                return execution.execute(request, body);
            })
            .defaultStatusHandler(status -> status.isError(), (req, res) -> {
                byte[] body;
                try {
                    body = res.getBody().readAllBytes();
                } catch (java.io.IOException e) {
                    body = new byte[0]; // corps illisible : on garde au moins le code HTTP pour le mapper
                }
                throw new UpstreamException(res.getStatusCode().value(), body);
            })
            .build();
    }
}
