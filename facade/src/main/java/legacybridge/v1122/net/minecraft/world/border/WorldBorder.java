// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.border;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldBorder {
    /** contains */
    public boolean func_177746_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) { return legacyBridgeAccess == null || legacyBridgeAccess.insideBorder(p0.func_177958_n(), p0.func_177952_p()); }
    protected WorldBorder() {}
    private legacybridge.facade.backend.Backend.WorldAccess legacyBridgeAccess;
    /** The modern world's border */
    public WorldBorder(legacybridge.facade.backend.Backend.WorldAccess access) { legacyBridgeAccess = access; }
    // ---- added by tools/stubgen --merge
    public double func_177726_b() {
        return -2.9999984E7D; // shortcut: 1.12.2's default edge; contains() asks the real border
    }
    public double func_177736_c() {
        return -2.9999984E7D; // shortcut: 1.12.2's default edge; contains() asks the real border
    }
    public double func_177728_d() {
        return 2.9999984E7D; // shortcut: 1.12.2's default edge; contains() asks the real border
    }
    public double func_177733_e() {
        return 2.9999984E7D; // shortcut: 1.12.2's default edge; contains() asks the real border
    }
}
