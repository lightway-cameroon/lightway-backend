package cm.lightway.gateway;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import cm.lightway.gateway.navigation.NavigationController;

@SpringBootTest(properties = {
    "eureka.client.enabled=false",
    "eureka.client.register-with-eureka=false",
    "eureka.client.fetch-registry=false"
})
class GatewayDiscoveryConfigTest {

    private static final HttpServer STUB_SERVER = startStubServer();

    @Autowired
    @Qualifier("authRestClient")
    private RestClient authRestClient;

    @Autowired
    @Qualifier("usersRestClient")
    private RestClient usersRestClient;

    @Autowired
    @Qualifier("navigationRestClient")
    private RestClient navigationRestClient;

    @Autowired
    private NavigationController navigationController;

    @Autowired
    @Qualifier("jwksRestTemplate")
    private RestTemplate jwksRestTemplate;

    @Autowired
    @LoadBalanced
    private RestClient.Builder loadBalancedBuilder;

    @DynamicPropertySource
    static void serviceInstances(DynamicPropertyRegistry registry) {
        String serviceUri = "http://127.0.0.1:" + STUB_SERVER.getAddress().getPort();
        registry.add("spring.cloud.discovery.client.simple.instances.auth-service[0].uri", () -> serviceUri);
        registry.add("spring.cloud.discovery.client.simple.instances.utilisateurs-service[0].uri", () -> serviceUri);
        registry.add("spring.cloud.discovery.client.simple.instances.navigation-service[0].uri", () -> serviceUri);
    }

    @AfterAll
    static void stopStubServer() {
        STUB_SERVER.stop(0);
    }

    @Test
    void routesRequestsToDiscoveredServiceInstances() {
        assertNotNull(authRestClient);
        assertNotNull(usersRestClient);
        assertNotNull(navigationRestClient);
        assertNotNull(jwksRestTemplate);
        assertNotNull(loadBalancedBuilder);

        assertEquals("/auth/probe", authRestClient.get().uri("/auth/probe").retrieve().body(String.class));
        assertEquals("/users/probe", usersRestClient.get().uri("/users/probe").retrieve().body(String.class));
        assertEquals("/navigation/probe", navigationRestClient.get().uri("/navigation/probe").retrieve().body(String.class));
        assertEquals("/.well-known/jwks.json", jwksRestTemplate.getForObject(
            "http://auth-service/.well-known/jwks.json", String.class));
    }

    @Test
    void driverRoleCannotCallAdministratorNavigationOperations() {
        SecurityContextHolder.getContext().setAuthentication(
            new TestingAuthenticationToken("driver", "n/a", "ROLE_CONDUCTEUR"));
        try {
            assertThrows(AccessDeniedException.class,
                () -> navigationController.adminTrips(0, 20, null, null));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private static HttpServer startStubServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                byte[] response = exchange.getRequestURI().getPath().getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, response.length);
                try (OutputStream body = exchange.getResponseBody()) {
                    body.write(response);
                }
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
}