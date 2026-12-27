// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldType {
    /** DEFAULT, FLAT, DEBUG_ALL_BLOCK_STATES: distinct, so a mod's "is this world flat" test isn't null == null */
    public static legacybridge.v1122.net.minecraft.world.WorldType field_77137_b = new WorldType("default");
    public static legacybridge.v1122.net.minecraft.world.WorldType field_77138_c = new WorldType("flat");
    public static legacybridge.v1122.net.minecraft.world.WorldType field_180272_g = new WorldType("debug_all_block_states");
    private final String name;
    protected WorldType() { this("default"); }
    private WorldType(String name) { this.name = name; }
    /** getName */
    public String func_77127_a() { return name; }
}
