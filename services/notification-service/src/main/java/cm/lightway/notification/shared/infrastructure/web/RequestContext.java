package cm.lightway.notification.shared.infrastructure.web;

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
}
