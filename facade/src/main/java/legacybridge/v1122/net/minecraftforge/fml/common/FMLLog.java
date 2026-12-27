package legacybridge.v1122.net.minecraftforge.fml.common;

/** 1.12.2 FMLLog: a logger named "FML" and String.format-style info/warning/severe (a mod's own format mistakes must not crash it). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLLog {
    public static org.apache.logging.log4j.Logger log = org.apache.logging.log4j.LogManager.getLogger("FML");

    protected FMLLog() {}

    private static String fmt(String format, Object[] args) {
        try { return args == null || args.length == 0 ? format : String.format(format, args); } catch (RuntimeException e) { return format; }
    }
    public static void info(String format, Object[] args) { log.info(fmt(format, args)); }
    public static void warning(String format, Object[] args) { log.warn(fmt(format, args)); }
    public static void severe(String format, Object[] args) { log.error(fmt(format, args)); }
    public static org.apache.logging.log4j.Logger getLogger() { return log; }
    // ---- added by tools/stubgen --merge
    public static void log(org.apache.logging.log4j.Level p0, java.lang.Throwable p1, java.lang.String p2, java.lang.Object[] p3) {
        legacybridge.facade.Stub.hit("FMLLog.log(Lorg/apache/logging/log4j/Level;Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V");
    }
}
