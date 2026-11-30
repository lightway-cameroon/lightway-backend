package cm.lightway.gateway.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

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
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(timeoutMs)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .requestInterceptor((request, body, execution) -> {
                    String id = MDC.get(CorrelationIdFilter.MDC_KEY);
                    if (id != null) request.getHeaders().set(CorrelationIdFilter.HEADER, id);
                    return execution.execute(request, body);
                })
                .defaultStatusHandler(status -> status.isError(), (req, res) -> {
                    byte[] body = res.getBody().readAllBytes();
                    throw new UpstreamException(res.getStatusCode().value(), body);
                })
                .build();
    }
}
