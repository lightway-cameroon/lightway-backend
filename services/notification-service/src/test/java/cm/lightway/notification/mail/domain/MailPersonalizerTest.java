package cm.lightway.notification.mail.domain;

import cm.lightway.notification.mail.domain.services.MailPersonalizer;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MailPersonalizerTest {

    @Test
    void replacesKnownPlaceholdersInTextAndKeepsUnknownOnes() {
        String rendered = MailPersonalizer.renderText(
                "Bonjour {{name}}, rôle : {{role}} ({{unknown}})",
                Map.of("name", "Ada Nguetsa", "role", "CONDUCTEUR")
        );

        assertEquals("Bonjour Ada Nguetsa, rôle : CONDUCTEUR ({{unknown}})", rendered);
    }

    @Test
    void escapesHtmlSpecialCharactersWhenRenderingHtml() {
        String rendered = MailPersonalizer.renderHtml(
                "<p>Bonjour {{ name }}!</p>",
                Map.of("name", "<script>alert('xss')</script> & \"co\"")
        );

        assertEquals(
                "<p>Bonjour &lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt; &amp; &quot;co&quot;!</p>",
                rendered
        );
    }
}
