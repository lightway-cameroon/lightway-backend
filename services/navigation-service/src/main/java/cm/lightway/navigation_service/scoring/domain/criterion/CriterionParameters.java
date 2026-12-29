package cm.lightway.navigation_service.scoring.domain.criterion;

import java.util.Map;

public record CriterionParameters(Map<String, Object> values) {

    public CriterionParameters {
        values = values == null ? Map.of() : Map.copyOf(values);
    }

    public double number(String key, double fallback) {
        Object value = values.get(key);
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String text) {
            return Double.parseDouble(text);
        }
        return fallback;
    }

    public String text(String key, String fallback) {
        Object value = values.get(key);
        return value == null ? fallback : value.toString();
    }
}
