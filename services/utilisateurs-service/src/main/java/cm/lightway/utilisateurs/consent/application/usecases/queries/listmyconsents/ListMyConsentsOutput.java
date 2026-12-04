package cm.lightway.utilisateurs.consent.application.usecases.queries.listmyconsents;

import cm.lightway.utilisateurs.consent.application.ConsentState;

import java.util.List;

public record ListMyConsentsOutput(List<ConsentState> consents) {
}
