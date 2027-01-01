package legacybridge.v1122.net.minecraft.world;

public class WorldType {
    /** DEFAULT, FLAT, DEBUG_ALL_BLOCK_STATES: distinct, so a mod's "is this world flat" test isn't null == null */
    public static WorldType field_77137_b = new WorldType("default");
    public static WorldType field_77138_c = new WorldType("flat");
    public static WorldType field_180272_g = new WorldType("debug_all_block_states");
    private final String name;
    public WorldType() { this("default"); }
    public WorldType(String name) { this.name = name; }
    /** getName */
    public String func_77127_a() { return name; }
}
