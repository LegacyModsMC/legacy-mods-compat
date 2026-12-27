package legacybridge.loader;

import legacybridge.core.scan.LegacyModScanner.ScanResult;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Shared state between the reader (discovery) and the class processor / language loader. */
public final class LegacyJars {
    private LegacyJars() {}

    /** Dotted package names whose classes come from claimed legacy jars. */
    static final Set<String> PACKAGES = ConcurrentHashMap.newKeySet();
    /** modId -> scan of the jar declaring it. */
    static final Map<String, ScanResult> BY_MOD_ID = new ConcurrentHashMap<>();

    static {
        // FML's @Optional stripping: a mod counts as present when it is one of the claimed legacy mods (or Forge itself)
        legacybridge.core.remap.LegacyRelocator.modPresent = id -> BY_MOD_ID.containsKey(id) || id.equals("forge") || id.equals("minecraft");
    }

    static boolean isLegacyClass(String dottedClassName) {
        int dot = dottedClassName.lastIndexOf('.');
        return PACKAGES.contains(dot < 0 ? "" : dottedClassName.substring(0, dot));
    }
}
