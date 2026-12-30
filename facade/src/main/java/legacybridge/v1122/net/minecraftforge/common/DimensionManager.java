// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DimensionManager {
    /** Legacy dimension id -> type, as Forge's registry (D22). The vanilla three are there from the start. */
    private static final java.util.Map<Integer, legacybridge.v1122.net.minecraft.world.DimensionType> DIMENSIONS = new java.util.concurrent.ConcurrentSkipListMap<>(java.util.Map.of(
            0, legacybridge.v1122.net.minecraft.world.DimensionType.OVERWORLD, -1, legacybridge.v1122.net.minecraft.world.DimensionType.NETHER, 1, legacybridge.v1122.net.minecraft.world.DimensionType.THE_END));

    public static void registerDimension(int id, legacybridge.v1122.net.minecraft.world.DimensionType type) {
        var old = DIMENSIONS.putIfAbsent(id, type);
        if (old != null && old != type) throw new IllegalArgumentException("Failed to register dimension for id " + id + ", One is already registered");
    }
    public static void unregisterDimension(int id) {
        if (DIMENSIONS.remove(id) == null) throw new IllegalArgumentException("Failed to unregister dimension for id " + id + "; No provider registered");
    }
    /** The lowest id nothing uses. */
    public static int getNextFreeDimId() {
        int id = 0;
        while (DIMENSIONS.containsKey(id)) id++;
        return id;
    }
    /** Only a wish in 1.12.2 too: the backend unloads a dimension once nothing is loaded in it. */
    public static void unloadWorld(int id) {}
    public static boolean isDimensionRegistered(int id) { return DIMENSIONS.containsKey(id); }
    public static legacybridge.v1122.net.minecraft.world.DimensionType getProviderType(int id) {
        var t = DIMENSIONS.get(id);
        if (t == null) throw new IllegalArgumentException("Could not get provider type for dimension " + id + ", does not exist");
        return t;
    }
    public static Integer[] getStaticDimensionIDs() { return DIMENSIONS.keySet().toArray(new Integer[0]); }
    /** The dimensions mods added (not the vanilla three): each becomes a data-pack dimension (D22). */
    public static java.util.Map<Integer, legacybridge.v1122.net.minecraft.world.DimensionType> legacyBridgeModDimensions() {
        var out = new java.util.TreeMap<Integer, legacybridge.v1122.net.minecraft.world.DimensionType>();
        DIMENSIONS.forEach((id, t) -> { if (t.legacyBridgeProviderClass() != null) out.put(id, t); });
        return out;
    }
    /** createProviderFor: a new instance of that dimension's provider class (its id set); null for the vanilla three. */
    public static legacybridge.v1122.net.minecraft.world.WorldProvider createProviderFor(int id) {
        Class c = getProviderType(id).legacyBridgeProviderClass();
        if (c == null) return null;
        try {
            var p = (legacybridge.v1122.net.minecraft.world.WorldProvider) c.getDeclaredConstructor().newInstance();
            p.setDimension(id);
            return p;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to create provider for dimension " + id, e);
        }
    }
    public static void setWorld(int p0, legacybridge.v1122.net.minecraft.world.WorldServer p1, legacybridge.v1122.net.minecraft.server.MinecraftServer p2) {
        legacybridge.facade.Stub.hit("DimensionManager.setWorld(ILnet/minecraft/world/WorldServer;Lnet/minecraft/server/MinecraftServer;)V");
    }
    public static legacybridge.v1122.net.minecraft.world.WorldServer getWorld(int p0) {
        return (legacybridge.v1122.net.minecraft.world.WorldServer) legacybridge.facade.backend.Backend.Holder.get().serverWorld(p0);
    }
    public static legacybridge.v1122.net.minecraft.world.WorldServer[] getWorlds() {
        return legacybridge.facade.world.BridgedWorld.serverWorlds().toArray(legacybridge.v1122.net.minecraft.world.WorldServer[]::new);
    }
    protected DimensionManager() {}
    // ---- added by tools/stubgen --merge
    /** The world's save folder (what holds playerdata/ and data/), null off a server. */
    public static java.io.File getCurrentSaveRootDirectory() {
        var root = legacybridge.facade.backend.Backend.Holder.get().saveRoot();
        return root == null ? null : root.toFile();
    }
    // ---- added by tools/stubgen --merge
    /** The dimensions loaded now (getStaticDimensionIDs: all there are). */
    public static java.lang.Integer[] getIDs() {
        return DIMENSIONS.keySet().stream().filter(id -> getWorld(id) != null).toArray(Integer[]::new);
    }
}
