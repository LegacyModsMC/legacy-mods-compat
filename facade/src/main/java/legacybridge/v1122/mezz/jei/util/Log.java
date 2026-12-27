package legacybridge.v1122.mezz.jei.util;

/** JEI 4.x's logger. */
public final class Log {
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("JEI");
    private Log() {}
    public static org.apache.logging.log4j.Logger get() { return LOG; }
}
