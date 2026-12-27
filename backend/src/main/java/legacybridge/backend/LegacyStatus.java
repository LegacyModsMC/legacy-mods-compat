package legacybridge.backend;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Outcome of each legacy mod's loading steps, reported by the loader (plugin layer) via
 * reflection, read by the smoke report. Game-layer side of the evidence trail.
 */
public final class LegacyStatus {
    private LegacyStatus() {}

    /** modId -> step -> "ok" or the failure summary. */
    private static final Map<String, Map<String, String>> STEPS = new ConcurrentHashMap<>();

    /** Called reflectively by the loader: report(modId, step, null) for success, else the error text. */
    public static void report(String modId, String step, String error) {
        STEPS.computeIfAbsent(modId, k -> new ConcurrentHashMap<>()).put(step, error == null ? "ok" : error);
        if (error == null) LegacyBridgeMod.LOG.info("legacy mod {}: {} ok", modId, step);
        else LegacyBridgeMod.LOG.error("legacy mod {}: {} FAILED: {}", modId, step, error);
    }

    public static Map<String, Map<String, String>> snapshot() {
        Map<String, Map<String, String>> out = new TreeMap<>();
        STEPS.forEach((k, v) -> out.put(k, new TreeMap<>(v)));
        return out;
    }
}
