package legacybridge.v1122.net.minecraft.launchwrapper;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;

/** 1.12.2 launchwrapper's log: printf-style lines. */
public class LogWrapper {
    public static void log(Level level, String format, Object... args) { LogManager.getLogger("LaunchWrapper").log(level, String.format(format, args)); }
    public static void log(Level level, Throwable t, String format, Object... args) { LogManager.getLogger("LaunchWrapper").log(level, String.format(format, args), t); }
    public static void severe(String format, Object... args) { log(Level.ERROR, format, args); }
    public static void warning(String format, Object... args) { log(Level.WARN, format, args); }
    public static void info(String format, Object... args) { log(Level.INFO, format, args); }
    public static void fine(String format, Object... args) { log(Level.DEBUG, format, args); }
}
