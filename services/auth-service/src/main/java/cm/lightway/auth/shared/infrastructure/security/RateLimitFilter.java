package cm.lightway.auth.shared.infrastructure.security;

import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import cm.lightway.auth.shared.infrastructure.web.RequestContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> PROTECTED_PATHS = Set.of(
            "/auth/login",
            "/auth/password/forgot"
    );
    private static final int MAX_TRACKED_KEYS = 10_000;

    private final AuthProperties properties;
    private final ProblemWriter problemWriter;
    private final Clock clock;
    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public RateLimitFilter(AuthProperties properties, ProblemWriter problemWriter, Clock clock) {
        this.properties = properties;
        this.problemWriter = problemWriter;
        this.clock = clock;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!properties.rateLimit().enabled()) {
            return true;
        }
        return !"POST".equalsIgnoreCase(request.getMethod())
                || !PROTECTED_PATHS.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long nowSeconds = clock.instant().getEpochSecond();
        int windowSeconds = Math.max(1, properties.rateLimit().windowSeconds());
        int maxRequests = Math.max(1, properties.rateLimit().maxRequests());
        String key = request.getRequestURI() + ":" + RequestContext.clientIp(request);

        if (counters.size() > MAX_TRACKED_KEYS) {
            counters.entrySet().removeIf(entry -> entry.getValue().isExpired(nowSeconds, windowSeconds));
        }

        WindowCounter counter = counters.compute(key, (k, existing) -> {
            if (existing == null || existing.isExpired(nowSeconds, windowSeconds)) {
                return new WindowCounter(nowSeconds, 1);
            }
            return existing.increment();
        });

        if (counter.count() > maxRequests) {
            problemWriter.write(
                    response,
                    HttpStatus.TOO_MANY_REQUESTS.value(),
                    "RATE_LIMITED",
                    "Trop de tentatives",
                    "Trop de requêtes, veuillez réessayer plus tard"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }

    private record WindowCounter(long windowStartSeconds, int count) {
        boolean isExpired(long nowSeconds, int windowSeconds) {
            return nowSeconds - windowStartSeconds >= windowSeconds;
        }

        WindowCounter increment() {
            return new WindowCounter(windowStartSeconds, count + 1);
        }
    }
}
