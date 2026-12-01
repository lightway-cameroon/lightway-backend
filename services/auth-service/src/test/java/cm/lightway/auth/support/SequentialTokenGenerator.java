package cm.lightway.auth.support;

import cm.lightway.auth.shared.application.OpaqueTokenGenerator;

import java.util.concurrent.atomic.AtomicInteger;

public class SequentialTokenGenerator implements OpaqueTokenGenerator {

    private final AtomicInteger counter = new AtomicInteger(0);

    @Override
    public String generate() {
        return "opaque-token-" + counter.incrementAndGet();
    }
}
