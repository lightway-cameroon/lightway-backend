package cm.lightway.navigation_service.scoring.application.usecases.queries.getrulesversion;

import cm.lightway.navigation_service.scoring.domain.exception.RulesVersionNotFoundException;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;

public final class GetRulesVersion {

    private final RulesVersionRepository rulesVersions;

    public GetRulesVersion(RulesVersionRepository rulesVersions) {
        this.rulesVersions = rulesVersions;
    }

    public GetRulesVersionOutput execute(GetRulesVersionInput input) {
        return rulesVersions.findById(input.rulesVersionId())
                .map(GetRulesVersionOutput::new)
                .orElseThrow(RulesVersionNotFoundException::new);
    }
}
