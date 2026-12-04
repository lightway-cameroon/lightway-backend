package cm.lightway.gateway.common;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;

@Component
public class GraphQlExceptionResolver extends DataFetcherExceptionResolverAdapter {
    private static final Logger log = LoggerFactory.getLogger(GraphQlExceptionResolver.class);

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        if (ex instanceof UpstreamException u) {
            ErrorMapper.Mapped m = ErrorMapper.map(u.status(), u.body());
            return build(env, m.code(), m.message(), m.extensions());
        }
        if (ex instanceof ResourceAccessException) { // service injoignable ou délai dépassé
            return build(env, "SERVICE_UNAVAILABLE", "Service momentanément indisponible", Map.of());
        }
        if (ex instanceof AccessDeniedException) {
            boolean anonymous = SecurityContextHolder.getContext().getAuthentication() == null
                || SecurityContextHolder.getContext().getAuthentication() instanceof AnonymousAuthenticationToken;
            return anonymous
                ? build(env, "UNAUTHENTICATED", "Jeton absent, invalide ou expiré", Map.of())
                : build(env, "FORBIDDEN", "Rôle insuffisant", Map.of());
        }
        log.error("Erreur non gérée", ex);
        return build(env, "INTERNAL", "Erreur interne", Map.of());
    }

    private static GraphQLError build(DataFetchingEnvironment env, String code, String message, Map<String, Object> ext) {
        Map<String, Object> extensions = new java.util.LinkedHashMap<>(ext);
        extensions.put("code", code);
        return GraphqlErrorBuilder.newError(env).message(message).extensions(extensions).build();
    }

}
