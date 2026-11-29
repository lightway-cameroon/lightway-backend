package cm.lightway.utilisateurs.shared.infrastructure.web;

import jakarta.servlet.http.HttpServletRequest;

public final class RequestContext {

    private RequestContext() {
    }

    public static String correlationId(HttpServletRequest request) {
        Object value = request.getAttribute(CorrelationIdFilter.ATTRIBUTE);
        if (value == null || value.toString().isBlank()) {
            return null;
        }
        return value.toString();
    }

    public static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
