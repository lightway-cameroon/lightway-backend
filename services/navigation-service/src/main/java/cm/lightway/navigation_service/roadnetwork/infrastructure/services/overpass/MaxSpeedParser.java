package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MaxSpeedParser {

    private static final Pattern SPEED_PATTERN = Pattern.compile(
            "^([0-9]+(?:\\.[0-9]+)?)\\s*(mph|km/h|kph)?$",
            Pattern.CASE_INSENSITIVE);
    private static final BigDecimal MPH_TO_KMH = new BigDecimal("1.609");

    private MaxSpeedParser() {
    }

    public static Integer parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        Matcher matcher = SPEED_PATTERN.matcher(value.trim());
        if (!matcher.matches()) {
            return null;
        }

        try {
            BigDecimal speed = new BigDecimal(matcher.group(1));
            if (speed.signum() <= 0) {
                return null;
            }
            if ("mph".equalsIgnoreCase(matcher.group(2))) {
                speed = speed.multiply(MPH_TO_KMH);
            }
            return speed.setScale(0, RoundingMode.HALF_UP).intValueExact();
        } catch (ArithmeticException exception) {
            return null;
        }
    }
}