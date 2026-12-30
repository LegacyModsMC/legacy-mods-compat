// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RandomPositionGenerator {
    /** findRandomTargetBlockTowards */
    public static legacybridge.v1122.net.minecraft.util.math.Vec3d func_75464_a(legacybridge.v1122.net.minecraft.entity.EntityCreature p0, int p1, int p2, legacybridge.v1122.net.minecraft.util.math.Vec3d p3) {
        return best(p0, p1, p2, p3.field_72450_a - p0.field_70165_t, p3.field_72449_c - p0.field_70161_v);
    }
    /** findRandomTarget: a random point within xz blocks across and y up or down.
     * Of ten tries the one the mob likes best (getBlockPathWeight), inside its home if it has one, as 1.12.2. shortcut: the navigator walks to the nearest reachable spot */
    public static legacybridge.v1122.net.minecraft.util.math.Vec3d func_75463_a(legacybridge.v1122.net.minecraft.entity.EntityCreature e, int xz, int y) { return best(e, xz, y, 0, 0); }
    private static legacybridge.v1122.net.minecraft.util.math.Vec3d best(legacybridge.v1122.net.minecraft.entity.EntityCreature e, int xz, int y, double dx, double dz) {
        var r = e.func_70681_au();
        legacybridge.v1122.net.minecraft.util.math.Vec3d best = null;
        float most = -99999F;
        for (int i = 0; i < 10; i++) {
            int ox = r.nextInt(2 * xz + 1) - xz, oy = r.nextInt(2 * y + 1) - y, oz = r.nextInt(2 * xz + 1) - xz;
            if (ox * dx + oz * dz < 0) continue; // the other way
            var at = new legacybridge.v1122.net.minecraft.util.math.BlockPos(Math.floor(e.field_70165_t) + ox, Math.floor(e.field_70163_u) + oy, Math.floor(e.field_70161_v) + oz);
            if (e.func_110175_bO() && !e.func_180485_d(at)) continue; // hasHome, isWithinHomeDistance
            if (!e.func_70661_as().func_188555_b(at)) continue; // canEntityStandOnPos
            float weight = e.func_180484_a(at);
            if (weight > most) { most = weight; best = new legacybridge.v1122.net.minecraft.util.math.Vec3d(at.func_177958_n() + 0.5, at.func_177956_o(), at.func_177952_p() + 0.5); }
        }
        return best;
    }
    protected RandomPositionGenerator() {}
    // ---- added by tools/stubgen --merge
    /** findRandomTargetBlockAwayFrom */
    public static legacybridge.v1122.net.minecraft.util.math.Vec3d func_75461_b(legacybridge.v1122.net.minecraft.entity.EntityCreature p0, int p1, int p2, legacybridge.v1122.net.minecraft.util.math.Vec3d p3) {
        return best(p0, p1, p2, p0.field_70165_t - p3.field_72450_a, p0.field_70161_v - p3.field_72449_c);
        }

}
