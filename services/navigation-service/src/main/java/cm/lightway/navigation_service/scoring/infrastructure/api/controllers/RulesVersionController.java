package cm.lightway.navigation_service.scoring.infrastructure.api.controllers;

import cm.lightway.navigation_service.scoring.application.usecases.commands.activaterulesversion.ActivateRulesVersion;
import cm.lightway.navigation_service.scoring.application.usecases.commands.activaterulesversion.ActivateRulesVersionInput;
import cm.lightway.navigation_service.scoring.application.usecases.commands.createrulesversion.CreateRulesVersion;
import cm.lightway.navigation_service.scoring.application.usecases.commands.createrulesversion.CreateRulesVersionInput;
import cm.lightway.navigation_service.scoring.application.usecases.commands.requestrecompute.RequestRecompute;
import cm.lightway.navigation_service.scoring.application.usecases.commands.requestrecompute.RequestRecomputeInput;
import cm.lightway.navigation_service.scoring.application.usecases.queries.getrulesversion.GetRulesVersion;
import cm.lightway.navigation_service.scoring.application.usecases.queries.getrulesversion.GetRulesVersionInput;
import cm.lightway.navigation_service.scoring.application.usecases.queries.listrulesversions.ListRulesVersions;
import cm.lightway.navigation_service.scoring.application.usecases.queries.listrulesversions.ListRulesVersionsInput;
import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.infrastructure.api.requests.CreateRulesVersionRequest;
import cm.lightway.navigation_service.scoring.infrastructure.api.requests.RequestRecomputeRequest;
import cm.lightway.navigation_service.scoring.infrastructure.api.responses.RecomputeJobResponse;
import cm.lightway.navigation_service.scoring.infrastructure.api.responses.RulesVersionResponse;
import cm.lightway.navigation_service.scoring.infrastructure.services.RecomputeJobProcessor;
import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/admin/navigation/rules-versions")
public class RulesVersionController {

    private final CreateRulesVersion createRulesVersion;
    private final ActivateRulesVersion activateRulesVersion;
    private final ListRulesVersions listRulesVersions;
    private final GetRulesVersion getRulesVersion;
    private final RequestRecompute requestRecompute;
    private final RecomputeJobProcessor recomputeJobProcessor;
    private final CurrentUserAccessor currentUser;

    public RulesVersionController(
            CreateRulesVersion createRulesVersion,
            ActivateRulesVersion activateRulesVersion,
            ListRulesVersions listRulesVersions,
            GetRulesVersion getRulesVersion,
            RequestRecompute requestRecompute,
            RecomputeJobProcessor recomputeJobProcessor,
            CurrentUserAccessor currentUser
    ) {
        this.createRulesVersion = createRulesVersion;
        this.activateRulesVersion = activateRulesVersion;
        this.listRulesVersions = listRulesVersions;
        this.getRulesVersion = getRulesVersion;
        this.requestRecompute = requestRecompute;
        this.recomputeJobProcessor = recomputeJobProcessor;
        this.currentUser = currentUser;
    }

    @GetMapping
    public RulesVersionResponse.ListResponse list() {
        var result = listRulesVersions.execute(new ListRulesVersionsInput());
        return new RulesVersionResponse.ListResponse(
                result.versions().stream().map(RulesVersionResponse::from).toList());
    }

    @GetMapping("/{id}")
    public RulesVersionResponse get(@PathVariable UUID id) {
        return RulesVersionResponse.from(
                getRulesVersion.execute(new GetRulesVersionInput(id)).version());
    }

    @PostMapping
    public ResponseEntity<RulesVersionResponse> create(@Valid @RequestBody CreateRulesVersionRequest request) {
        List<RuleCriterion> criteria = request.criteria().stream()
                .map(item -> new RuleCriterion(
                        item.criterionCode(),
                        Boolean.TRUE.equals(item.enabled()),
                        item.weight(),
                        item.parameters() == null ? Map.of() : item.parameters()))
                .toList();
        var result = createRulesVersion.execute(new CreateRulesVersionInput(
                criteria, currentUser.require().id()));
        RulesVersionResponse response = RulesVersionResponse.from(result.version());
        return ResponseEntity
                .created(URI.create("/admin/navigation/rules-versions/" + response.id()))
                .body(response);
    }

    @PostMapping("/{id}/activate")
    public RulesVersionResponse activate(@PathVariable UUID id) {
        var result = activateRulesVersion.execute(new ActivateRulesVersionInput(
                id, currentUser.require().id()));
        return RulesVersionResponse.from(result.version());
    }

    @PostMapping("/{id}/recompute")
    public ResponseEntity<RecomputeJobResponse> recompute(
            @PathVariable UUID id,
            @RequestBody(required = false) RequestRecomputeRequest request
    ) {
        List<UUID> tripIds = request == null || request.tripIds() == null ? List.of() : request.tripIds();
        var result = requestRecompute.execute(new RequestRecomputeInput(
                id, tripIds, currentUser.require().id()));
        recomputeJobProcessor.processAsync(result.job().id());
        RecomputeJobResponse response = RecomputeJobResponse.from(result.job());
        return ResponseEntity
                .accepted()
                .location(URI.create("/admin/navigation/recompute-jobs/" + response.id()))
                .body(response);
    }
}
