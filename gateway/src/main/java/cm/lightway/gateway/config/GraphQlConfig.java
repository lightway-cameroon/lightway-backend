package cm.lightway.gateway.config;

import graphql.analysis.MaxQueryComplexityInstrumentation;
import graphql.analysis.MaxQueryDepthInstrumentation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GraphQlConfig {

    @Bean
    MaxQueryDepthInstrumentation maxDepth(GatewayProperties p) {
        return new MaxQueryDepthInstrumentation(p.maxQueryDepth());
    }

    @Bean
    MaxQueryComplexityInstrumentation maxComplexity(GatewayProperties p) {
        return new MaxQueryComplexityInstrumentation(p.maxQueryComplexity());
    }
}
