package legacybridge.v1122.net.minecraft.world.gen.structure;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MapGenStructureIO {
    private static final java.util.Map<String, Class> STARTS = new java.util.HashMap<>(), COMPONENTS = new java.util.HashMap<>();
    /** registerComponent */
    public static void func_143034_b(Class c, String name) { COMPONENTS.put(name, c); }
    /** registerStructure */
    public static void func_143031_a(Class c, String name) { STARTS.put(name, c); }
    public static Class legacyBridgeStart(String name) { return STARTS.get(name); }
    public static Class legacyBridgeComponent(String name) { return COMPONENTS.get(name); }
    protected MapGenStructureIO() {}
}
