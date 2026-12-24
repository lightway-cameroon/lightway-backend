package cm.lightway.notification.mail.application.gateways;

import java.util.UUID;

public interface ProcessedEventStore {

    boolean markIfNew(UUID eventId);

    void unmark(UUID eventId);
}
