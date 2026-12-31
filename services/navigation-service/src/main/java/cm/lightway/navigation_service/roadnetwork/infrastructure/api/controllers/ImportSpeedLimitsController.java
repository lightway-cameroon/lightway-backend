package cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits.ImportSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits.ImportSpeedLimitsInput;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses.ImportSpeedLimitsResponse;
import cm.lightway.navigation_service.roadnetwork.domain.enums.SpeedLimitImportFormat;
import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/admin/navigation/speed-limits/import")
public class ImportSpeedLimitsController {

    private final ImportSpeedLimits importSpeedLimits;
    private final CurrentUserAccessor currentUser;

    public ImportSpeedLimitsController(ImportSpeedLimits importSpeedLimits, CurrentUserAccessor currentUser) {
        this.importSpeedLimits = importSpeedLimits;
        this.currentUser = currentUser;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportSpeedLimitsResponse importFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam SpeedLimitImportFormat format) throws IOException {
        var result = importSpeedLimits.execute(new ImportSpeedLimitsInput(
                new String(file.getBytes(), StandardCharsets.UTF_8), format, currentUser.require().id()));
        return new ImportSpeedLimitsResponse(
                result.imported(),
                result.rejected(),
                result.errors().stream()
                        .map(error -> new ImportSpeedLimitsResponse.Error(error.line(), error.reason()))
                        .toList());
    }
}