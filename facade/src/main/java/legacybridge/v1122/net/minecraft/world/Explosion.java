// Started as a GENERATED STUB (tools/stubgen); now 1.12.2's Explosion.
package legacybridge.v1122.net.minecraft.world;

import legacybridge.v1122.net.minecraft.util.math.BlockPos;

/**
 * 1.12.2's explosion, for mods that build one themselves (IC2's PointExplosion, ExplosionIC2 extend it):
 * doExplosionA finds the blocks (rays out from the centre, as 1.12.2) and pushes and hurts the legacy entities near;
 * doExplosionB destroys the blocks. A 1.12.2 vanilla block is a modern block here, so the modern game breaks it
 * with its own drops (a chest keeps its contents); a mod's block goes through its own code (onBlockExploded).
 * World.createExplosion / newExplosion use the modern game's explosion instead (it also hurts modern mobs).
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Explosion {
    public final java.util.Random random = new java.util.Random();
    public final World world;
    public final legacybridge.v1122.net.minecraft.entity.Entity exploder;
    public final double x, y, z;
    public final float size;
    public final boolean causesFire, damagesTerrain;
    public final java.util.List<BlockPos> affected = new java.util.ArrayList<>();
    public final legacybridge.v1122.net.minecraft.util.math.Vec3d position;

    public Explosion(World world, legacybridge.v1122.net.minecraft.entity.Entity exploder, double x, double y, double z, float size, boolean flaming, boolean smoking) {
        this.world = world; this.exploder = exploder; this.x = x; this.y = y; this.z = z; this.size = size;
        this.causesFire = flaming; this.damagesTerrain = smoking;
        this.position = new legacybridge.v1122.net.minecraft.util.math.Vec3d(x, y, z);
        // 1.12.2's public fields, mirrored for mods that read them directly
        field_82755_b = smoking; field_77287_j = world; field_77284_b = x; field_77285_c = y; field_77282_d = z;
        field_77283_e = exploder; field_77280_f = size; field_77281_g = affected;
    }
    protected Explosion() { this(null, null, 0, 0, 0, 0, false, false); }

    /** doExplosionA: the blocks a 16x16x16 grid of rays from the centre breaks, and the legacy entities near pushed and hurt. */
    public void func_77278_a() {
        java.util.Set<BlockPos> set = new java.util.HashSet<>();
        for (int i = 0; i < 16; i++) for (int j = 0; j < 16; j++) for (int k = 0; k < 16; k++) {
            if (i != 0 && i != 15 && j != 0 && j != 15 && k != 0 && k != 15) continue;
            double dx = i / 15D * 2 - 1, dy = j / 15D * 2 - 1, dz = k / 15D * 2 - 1, len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            dx /= len; dy /= len; dz /= len;
            float power = size * (0.7F + world.field_73012_v.nextFloat() * 0.6F);
            double px = x, py = y, pz = z;
            for (; power > 0; power -= 0.22500001F) {
                BlockPos pos = new BlockPos((int) Math.floor(px), (int) Math.floor(py), (int) Math.floor(pz));
                var state = world.func_180495_p(pos);
                if (!world.func_175623_d(pos)) power -= (state.func_177230_c().getExplosionResistance(world, pos, exploder, this) + 0.3F) * 0.3F;
                if (power > 0 && !world.func_175623_d(pos)) set.add(pos);
                px += dx * 0.3; py += dy * 0.3; pz += dz * 0.3;
            }
        }
        affected.addAll(set);
        float r = size * 2;
        var box = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(Math.floor(x - r - 1), Math.floor(y - r - 1), Math.floor(z - r - 1), Math.floor(x + r + 1), Math.floor(y + r + 1), Math.floor(z + r + 1));
        for (Object o : world.func_72839_b(exploder, box)) {
            var e = (legacybridge.v1122.net.minecraft.entity.Entity) o;
            double d = Math.sqrt(e.func_70092_e(x, y, z)) / r;
            if (d > 1) continue;
            double ex = e.field_70165_t - x, ey = e.field_70163_u + e.func_70047_e() - y, ez = e.field_70161_v - z, el = Math.sqrt(ex * ex + ey * ey + ez * ez);
            if (el == 0) continue;
            double impact = 1 - d; // shortcut: no block occlusion (1.12.2 getBlockDensity)
            e.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.func_94539_a(this), (float) (int) ((impact * impact + impact) / 2 * 7 * r + 1));
            e.field_70159_w += ex / el * impact; e.field_70181_x += ey / el * impact; e.field_70179_y += ez / el * impact;
        }
    }

    /** doExplosionB: the sound, then every affected block destroyed (drops with chance 1/size). shortcut: no particles or fire. */
    public void func_77279_a(boolean spawnParticles) {
        if (world.field_72995_K) return;
        world.func_184148_a(null, x, y, z, legacybridge.v1122.net.minecraft.init.SoundEvents.field_187539_bB, legacybridge.v1122.net.minecraft.util.SoundCategory.BLOCKS, 4F, (1F + (world.field_73012_v.nextFloat() - world.field_73012_v.nextFloat()) * 0.2F) * 0.7F);
        if (!damagesTerrain) return;
        for (BlockPos pos : affected) {
            if (world.func_175623_d(pos)) continue;
            var state = world.func_180495_p(pos);
            var block = state.func_177230_c();
            var id = block.getRegistryName();
            if (world instanceof legacybridge.facade.world.BridgedWorld bw && id != null && id.func_110624_b().equals("minecraft")) {
                bw.access().destroyBlock(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), random.nextFloat() <= 1F / size);
                continue;
            }
            if (block.func_149659_a(this)) block.func_180653_a(world, pos, state, 1F / size, 0);
            block.onBlockExploded(world, pos, this);
        }
    }

    /** getExplosivePlacedBy */
    public legacybridge.v1122.net.minecraft.entity.EntityLivingBase func_94613_c() {
        return exploder instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l ? l : null;
    }
    /** getAffectedBlockPositions */
    public java.util.List func_180343_e() { return affected; }
    public legacybridge.v1122.net.minecraft.util.math.Vec3d getPosition() { return position; }
    // ---- added by tools/stubgen --merge
    public boolean field_82755_b;
    public legacybridge.v1122.net.minecraft.world.World field_77287_j;
    public double field_77284_b;
    public double field_77285_c;
    public double field_77282_d;
    public legacybridge.v1122.net.minecraft.entity.Entity field_77283_e;
    public float field_77280_f;
    public java.util.List field_77281_g;
    public Explosion(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.Entity p1, double p2, double p3, double p4, float p5, java.util.List p6) {
        this(p0, p1, p2, p3, p4, p5, false, true, p6);
    }
    public Explosion(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.Entity p1, double p2, double p3, double p4, float p5, boolean p6, boolean p7, java.util.List p8) {
        this(p0, p1, p2, p3, p4, p5, p6, p7);
        affected.addAll(p8);
    }
    /** clearAffectedBlockPositions */
    public void func_180342_d() { affected.clear(); }
}
