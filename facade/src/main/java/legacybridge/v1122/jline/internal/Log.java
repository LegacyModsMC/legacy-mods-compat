// Forge 1.12.2's console library had its own small logger, which mods picked up by mistake (OpenModsLib): it goes to the game's log.
package legacybridge.v1122.jline.internal;

public final class Log {
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("LegacyBridge");
    private Log() {}
    private static String text(Object[] parts) { return java.util.Arrays.stream(parts).map(String::valueOf).collect(java.util.stream.Collectors.joining()); }
    public static void trace(Object... m) { LOG.trace(text(m)); }
    public static void debug(Object... m) { LOG.debug(text(m)); }
    public static void info(Object... m) { LOG.info(text(m)); }
    public static void warn(Object... m) { LOG.warn(text(m)); }
    public static void error(Object... m) { LOG.error(text(m)); }
}
