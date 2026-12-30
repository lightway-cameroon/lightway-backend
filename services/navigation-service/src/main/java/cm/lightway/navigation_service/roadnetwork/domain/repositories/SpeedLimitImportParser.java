package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportParseResult;
import cm.lightway.navigation_service.roadnetwork.domain.enums.SpeedLimitImportFormat;

public interface SpeedLimitImportParser {

    SpeedLimitImportParseResult parse(String content, SpeedLimitImportFormat format);
}