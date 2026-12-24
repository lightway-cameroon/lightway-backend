package cm.lightway.notification.mail.domain.services;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MailPersonalizer {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{\\s*([a-zA-Z0-9_.-]+)\\s*}}");

    private MailPersonalizer() {
    }

    public static String renderText(String template, Map<String, String> variables) {
        if (template == null) {
            return null;
        }
        return replacePlaceholders(template, variables, false);
    }

    public static String renderHtml(String template, Map<String, String> variables) {
        if (template == null) {
            return null;
        }
        return replacePlaceholders(template, variables, true);
    }

    private static String replacePlaceholders(String input, Map<String, String> variables, boolean escapeHtml) {
        if (variables == null || variables.isEmpty()) {
            return input;
        }
        Matcher matcher = PLACEHOLDER.matcher(input);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            String rawValue = variables.get(key);
            if (rawValue == null) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
            } else {
                String value = escapeHtml ? escapeHtml(rawValue) : rawValue;
                matcher.appendReplacement(result, Matcher.quoteReplacement(value));
            }
        }
        matcher.appendTail(result);
        return result.toString();
    }

    static String escapeHtml(String value) {
        StringBuilder escaped = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&' -> escaped.append("&amp;");
                case '<' -> escaped.append("&lt;");
                case '>' -> escaped.append("&gt;");
                case '"' -> escaped.append("&quot;");
                case '\'' -> escaped.append("&#39;");
                default -> escaped.append(c);
            }
        }
        return escaped.toString();
    }
}
