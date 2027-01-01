package legacybridge.backend;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Outcome of each legacy mod's loading steps, reported by the loader (plugin layer) via
 * reflection, read by the smoke report. Game-layer side of the evidence trail.
 */
public final class LegacyStatus {
    private LegacyStatus() {}

    /** modId -> step -> "ok" or the failure summary. */
    private static final Map<String, Map<String, String>> STEPS = new ConcurrentHashMap<>();

    /** modId -> the first step that failed and why, by mod id. What follows from it ("skipped: ...") is left out. */
    private static final Map<String, String> FAILURES = new ConcurrentSkipListMap<>();
    /** The failures NeoForge's screen before the title has shown already. */
    private static final Set<String> SHOWN = ConcurrentHashMap.newKeySet();

    /** Called reflectively by the loader: report(modId, step, null) for success, else the error text. */
    public static void report(String modId, String step, String error) {
        STEPS.computeIfAbsent(modId, k -> new ConcurrentHashMap<>()).put(step, error == null ? "ok" : error);
        if (error != null && !error.startsWith("skipped: ")) FAILURES.putIfAbsent(modId, step + ": " + error);
        if (error == null) LegacyBridgeMod.LOG.info("legacy mod {}: {} ok", modId, step);
        else LegacyBridgeMod.LOG.error("legacy mod {}: {} FAILED: {}", modId, step, error);
    }

    /** modId -> its first failed step and why. */
    static Map<String, String> failures() { return FAILURES; }

    public static Map<String, Map<String, String>> snapshot() {
        Map<String, Map<String, String>> out = new TreeMap<>();
        STEPS.forEach((k, v) -> out.put(k, new TreeMap<>(v)));
        return out;
    }

    /** What a player reads about a failed mod: two lines, without the place in the code (the log has it). */
    static String text(String name, String failure) {
        int at = failure.indexOf(" @ ");
        String why = at < 0 ? failure : failure.substring(0, at);
        return name + " (1.12.2 mod) did not load properly: some or all of it won't work\n\u00a77" + (why.length() > 200 ? why.substring(0, 200) + "..." : why);
    }

    private static String text(String modId) {
        return text(legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().legacyContainer(modId).getName(), FAILURES.get(modId));
    }

    /** Client, once every mod has loaded: NeoForge lists these before the title screen, beside its button to the log. */
    static void warn() {
        for (String modId : FAILURES.keySet())
            if (SHOWN.add(modId)) net.neoforged.fml.ModLoader.addLoadingIssue(net.neoforged.fml.ModLoadingIssue.warning("{0}", text(modId))); // not a translation key: NeoForge uses an unknown one as the pattern
    }

    /** What that screen could not show (a failure as the world started, a dedicated server's mods), told in chat to the world's owner and to operators. */
    static void tell(net.minecraft.server.level.ServerPlayer player) {
        if (!player.level().getServer().isSingleplayerOwner(player.nameAndId())
                && !player.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)) return;
        for (String modId : FAILURES.keySet())
            if (!SHOWN.contains(modId)) player.sendSystemMessage(net.minecraft.network.chat.Component.literal(text(modId)).withStyle(net.minecraft.ChatFormatting.YELLOW));
    }
}
