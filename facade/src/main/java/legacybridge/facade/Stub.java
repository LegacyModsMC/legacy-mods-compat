package legacybridge.facade;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

/**
 * Called by every not-yet-implemented generated facade member.
 *
 * Default ("lenient") mode: record the hit, log the first one per member, and let the caller
 * continue with a default value, so a mod's start-up runs as far as possible and the hit list
 * becomes the work list. Strict mode (-Dlegacybridge.strictStubs=true, used by tests) throws instead.
 */
public final class Stub {
    private static final Map<String, LongAdder> HITS = new ConcurrentHashMap<>();
    private static final boolean STRICT = Boolean.getBoolean("legacybridge.strictStubs");

    private Stub() {}

    public static void hit(String member) {
        LongAdder n = HITS.computeIfAbsent(member, k -> {
            System.err.println("[LegacyBridge] unimplemented legacy API: " + k);
            return new LongAdder();
        });
        n.increment();
        if (STRICT) throw new UnsupportedOperationException("Legacy API not implemented yet: " + member);
    }

    /** Snapshot of member -> hit count, for the stub-hit report. */
    public static Map<String, Long> hits() {
        Map<String, Long> out = new java.util.TreeMap<>();
        HITS.forEach((k, v) -> out.put(k, v.sum()));
        return out;
    }

    public static void reset() { HITS.clear(); }
}
