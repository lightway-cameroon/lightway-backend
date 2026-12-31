package cm.lightway.navigation_service.scoring.application.usecases.commands.activaterulesversion;

import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.domain.exception.InvalidRulesVersionException;
import cm.lightway.navigation_service.scoring.domain.exception.RulesVersionNotFoundException;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionAudit;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;

public final class ActivateRulesVersion {

    private final RulesVersionRepository rulesVersions;
    private final RulesVersionAudit audit;
    private final Clock clock;

    public ActivateRulesVersion(
            RulesVersionRepository rulesVersions,
            RulesVersionAudit audit,
            Clock clock
    ) {
        this.rulesVersions = rulesVersions;
        this.audit = audit;
        this.clock = clock;
    }

    public ActivateRulesVersionOutput execute(ActivateRulesVersionInput input) {
        RulesVersion version = rulesVersions.findById(input.rulesVersionId())
                .orElseThrow(RulesVersionNotFoundException::new);
        if (version.status() == RulesVersionStatus.ACTIVE) {
            return new ActivateRulesVersionOutput(version);
        }
        if (version.status() != RulesVersionStatus.BROUILLON) {
            throw new InvalidRulesVersionException(
                    "Seule une version brouillon peut être activée");
        }

        Instant now = clock.instant();
        rulesVersions.findActive().ifPresent(active -> rulesVersions.save(new RulesVersion(
                active.id(),
                active.versionNumber(),
                RulesVersionStatus.ARCHIVEE,
                active.createdAt(),
                active.activatedAt(),
                active.criteria()
        )));

        RulesVersion activated = rulesVersions.save(new RulesVersion(
                version.id(),
                version.versionNumber(),
                RulesVersionStatus.ACTIVE,
                version.createdAt(),
                now,
                version.criteria()
        ));
        audit.record("RULES_VERSION_ACTIVATED", activated.id(), input.authorId(), Map.of(
                "versionNumber", activated.versionNumber()
        ));
        return new ActivateRulesVersionOutput(activated);
    }
}
