// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityXPOrb extends legacybridge.v1122.net.minecraft.entity.Entity {
    /** an orb worth p4 points; World.spawnEntity makes it a real one */
    public EntityXPOrb(legacybridge.v1122.net.minecraft.world.World p0, double p1, double p2, double p3, int p4) {
        super(p0);
        func_70105_a(0.5F, 0.5F);
        func_70107_b(p1, p2, p3);
        field_70530_e = p4;
    }
    /** getXPSplit: the biggest orb size that fits in p0 points (never 0: mods loop until their points are used up) */
    public static int func_70527_a(int p0) {
        for (int size : new int[] {2477, 1237, 617, 307, 149, 73, 37, 17, 7, 3}) if (p0 >= size) return size;
        return 1;
    }
    public EntityXPOrb(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
        func_70105_a(0.25F, 0.25F);
    }
    protected EntityXPOrb() {}
    // ---- added by tools/stubgen --merge
    public int field_70530_e;
    /** getXpValue */
    public int func_70526_d() { return field_70530_e; }
}
