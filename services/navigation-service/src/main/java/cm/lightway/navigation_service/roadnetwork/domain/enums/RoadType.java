package cm.lightway.navigation_service.roadnetwork.domain.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public enum RoadType {
    AUTOROUTE("motorway", "motorway_link"),
    ROUTE_NATIONALE("trunk", "trunk_link"),
    PRIMAIRE("primary", "primary_link"),
    SECONDAIRE("secondary", "secondary_link"),
    TERTIAIRE("tertiary", "tertiary_link"),
    NON_CLASSEE("unclassified"),
    RESIDENTIELLE("residential"),
    ZONE_DE_RENCONTRE("living_street");

    private final List<String> osmValues;

    RoadType(String... osmValues) {
        this.osmValues = List.copyOf(Arrays.asList(osmValues));
    }

    public List<String> osmValues() {
        return osmValues;
    }

    public static Optional<RoadType> fromOsmValue(String value) {
        if (value == null) {
            return Optional.empty();
        }

        String normalizedValue = value.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(roadType -> roadType.osmValues.contains(normalizedValue))
                .findFirst();
    }
}