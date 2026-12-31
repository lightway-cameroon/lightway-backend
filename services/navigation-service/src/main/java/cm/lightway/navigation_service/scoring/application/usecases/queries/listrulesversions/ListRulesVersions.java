package cm.lightway.navigation_service.scoring.application.usecases.queries.listrulesversions;

import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;

public final class ListRulesVersions {

    private final RulesVersionRepository rulesVersions;

    public ListRulesVersions(RulesVersionRepository rulesVersions) {
        this.rulesVersions = rulesVersions;
    }

    public ListRulesVersionsOutput execute(ListRulesVersionsInput input) {
        return new ListRulesVersionsOutput(rulesVersions.findAllOrderedByVersionNumberDesc());
    }
}
