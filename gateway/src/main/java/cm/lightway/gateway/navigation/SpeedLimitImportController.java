package cm.lightway.gateway.navigation;

import cm.lightway.gateway.common.CallerToken;
import cm.lightway.gateway.navigation.RoadAdminModels.ImportSpeedLimitsResponse;
import cm.lightway.gateway.navigation.RoadAdminModels.SpeedLimitImportFormat;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/navigation/speed-limits")
public class SpeedLimitImportController {

    private final RestClient navigation;

    public SpeedLimitImportController(@Qualifier("navigationRestClient") RestClient navigation) {
        this.navigation = navigation;
    }

    @PostMapping(path = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ImportSpeedLimitsResponse importFile(
        @RequestPart("file") MultipartFile file,
        @RequestParam("format") SpeedLimitImportFormat format) throws IOException {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename() == null ? "import" : file.getOriginalFilename();
            }
        });
        body.add("format", format.name());

        return navigation.post()
            .uri("/admin/navigation/speed-limits/import")
            .header("Authorization", CallerToken.bearer())
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(body)
            .retrieve()
            .body(ImportSpeedLimitsResponse.class);
    }
}
