package industries.angelic.mobbackportone.bridge.runtime;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import industries.angelic.mobbackportone.MobBackportOne;

/** Called by converted code that reaches a 1.20 member the bridge doesn't cover yet. */
public final class MissingBridge {

    private static final Set<String> REPORTED = Collections.synchronizedSet(new HashSet<String>());

    private MissingBridge() {}

    /** Logs the gap once and returns the exception for the caller to throw. */
    public static RuntimeException fail(String message) {
        if (REPORTED.add(message)) MobBackportOne.LOG.error(message);
        return new UnsupportedOperationException(message);
    }
}
