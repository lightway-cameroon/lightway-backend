package cm.lightway.gateway.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.slf4j.MDC;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.restclient.autoconfigure.RestClientBuilderConfigurer;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import cm.lightway.gateway.common.CorrelationIdFilter;
import cm.lightway.gateway.common.UpstreamException;

@Configuration
public class RestClientsConfig {

    @Bean
    @LoadBalanced
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    RestClient.Builder loadBalancedRestClientBuilder(RestClientBuilderConfigurer configurer) {
        return configurer.configure(RestClient.builder());
    }

    @Bean
    @Primary
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    RestClient.Builder restClientBuilder(RestClientBuilderConfigurer configurer) {
        return configurer.configure(RestClient.builder());
    }

    @Bean
    @LoadBalanced
    RestTemplate jwksRestTemplate(GatewayProperties p) {
        return new RestTemplate(requestFactory(p.timeoutMs()));
    }

    @Bean
    RestClient authRestClient(@LoadBalanced RestClient.Builder builder, GatewayProperties p) {
        return build(builder, p.authUrl(), p.timeoutMs());
    }

    @Bean
    RestClient usersRestClient(@LoadBalanced RestClient.Builder builder, GatewayProperties p) {
        return build(builder, p.usersUrl(), p.timeoutMs());
    }

    @Bean
    RestClient navigationRestClient(@LoadBalanced RestClient.Builder builder, GatewayProperties p) {
        return build(builder, p.navigationUrl(), p.timeoutMs());
    }

    private RestClient build(RestClient.Builder builder, String baseUrl, int timeoutMs) {
        return builder.clone()
            .baseUrl(baseUrl)
            .requestFactory(requestFactory(timeoutMs))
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

    private JdkClientHttpRequestFactory requestFactory(int timeoutMs) {
        HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofMillis(timeoutMs)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        return factory;
    }
}
