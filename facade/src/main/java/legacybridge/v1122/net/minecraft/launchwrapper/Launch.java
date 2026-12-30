package legacybridge.v1122.net.minecraft.launchwrapper;

/** 1.12.2's launch wrapper: only the blackboard mods read ("fml.deobfuscatedEnvironment": the mods use SRG names, so false). */
public class Launch {
    public static final java.util.Map<String, Object> blackboard = new java.util.HashMap<>(java.util.Map.of("fml.deobfuscatedEnvironment", Boolean.FALSE));
    public static final LaunchClassLoader classLoader = new LaunchClassLoader();
    protected Launch() {}
    /** the game folder */
    public static java.io.File minecraftHome = new java.io.File(".");
}
