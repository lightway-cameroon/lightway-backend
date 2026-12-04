package cm.lightway.utilisateurs.consent.infrastructure.configuration;

import cm.lightway.utilisateurs.consent.application.usecases.commands.setconsent.SetConsent;
import cm.lightway.utilisateurs.consent.application.usecases.queries.listmyconsents.ListMyConsents;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentRepository;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentSubjectRepository;
import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ConsentModuleConfiguration {

    @Bean
    SetConsent setConsent(
            ConsentSubjectRepository subjects,
            ConsentRepository consents,
            DomainEventPublisher events,
            Clock clock
    ) {
        return new SetConsent(subjects, consents, events, clock);
    }

    @Bean
    ListMyConsents listMyConsents(ConsentSubjectRepository subjects, ConsentRepository consents) {
        return new ListMyConsents(subjects, consents);
    }
}
