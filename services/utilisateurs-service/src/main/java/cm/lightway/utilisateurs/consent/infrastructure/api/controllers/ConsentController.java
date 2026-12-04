package cm.lightway.utilisateurs.consent.infrastructure.api.controllers;

import cm.lightway.utilisateurs.consent.application.usecases.commands.setconsent.SetConsent;
import cm.lightway.utilisateurs.consent.application.usecases.commands.setconsent.SetConsentInput;
import cm.lightway.utilisateurs.consent.application.usecases.queries.listmyconsents.ListMyConsents;
import cm.lightway.utilisateurs.consent.application.usecases.queries.listmyconsents.ListMyConsentsInput;
import cm.lightway.utilisateurs.consent.domain.enums.ConsentPurpose;
import cm.lightway.utilisateurs.consent.infrastructure.api.requests.SetConsentRequest;
import cm.lightway.utilisateurs.consent.infrastructure.api.responses.ConsentResponse;
import cm.lightway.utilisateurs.shared.infrastructure.security.CurrentUserAccessor;
import cm.lightway.utilisateurs.shared.infrastructure.web.RequestContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users/me/consents")
public class ConsentController {

    private final ListMyConsents listMyConsents;
    private final SetConsent setConsent;
    private final CurrentUserAccessor currentUser;

    public ConsentController(ListMyConsents listMyConsents, SetConsent setConsent, CurrentUserAccessor currentUser) {
        this.listMyConsents = listMyConsents;
        this.setConsent = setConsent;
        this.currentUser = currentUser;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ConsentResponse> list() {
        var caller = currentUser.require();
        return listMyConsents.execute(new ListMyConsentsInput(caller.id())).consents().stream()
                .map(ConsentResponse::from)
                .toList();
    }

    @PutMapping("/{purpose}")
    @Transactional
    public ConsentResponse set(
            @PathVariable ConsentPurpose purpose,
            @Valid @RequestBody SetConsentRequest body,
            HttpServletRequest request
    ) {
        var caller = currentUser.require();
        var output = setConsent.execute(new SetConsentInput(
                caller.id(),
                purpose,
                body.accepted(),
                body.textVersion(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return ConsentResponse.from(output.consent());
    }
}
