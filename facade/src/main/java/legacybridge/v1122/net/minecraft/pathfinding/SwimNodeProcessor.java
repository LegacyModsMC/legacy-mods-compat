package legacybridge.v1122.net.minecraft.pathfinding;

import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.IBlockAccess;

/** Swimming mobs: one block in any direction, as long as the whole body stays in the water. */
public class SwimNodeProcessor extends NodeProcessor {
    @Override public PathPoint func_186318_b() {
        var box = field_186326_b.func_174813_aQ();
        return func_176159_a((int) Math.floor(box.field_72340_a), (int) Math.floor(box.field_72338_b + 0.5), (int) Math.floor(box.field_72339_c));
    }
    @Override public PathPoint func_186325_a(double x, double y, double z) {
        double half = field_186326_b.field_70130_N / 2;
        return func_176159_a((int) Math.floor(x - half), (int) Math.floor(y + 0.5), (int) Math.floor(z - half));
    }
    @Override public int func_186320_a(PathPoint[] options, PathPoint from, PathPoint target, float maxDistance) {
        int n = 0;
        for (var side : EnumFacing.values()) {
            int x = from.field_75839_a + side.func_82601_c(), y = from.field_75837_b + side.func_96559_d(), z = from.field_75838_c + side.func_82599_e();
            if (func_186319_a(field_176169_a, x, y, z, field_186326_b, field_176168_c, field_176165_d, field_176166_e, false, false) != PathNodeType.WATER) continue;
            var p = func_176159_a(x, y, z);
            if (!p.field_75842_i && p.func_75829_a(target) < maxDistance) options[n++] = p;
        }
        return n;
    }
    @Override public PathNodeType func_186319_a(IBlockAccess blocks, int x, int y, int z, EntityLiving mob, int xSize, int ySize, int zSize, boolean canBreakDoors, boolean canEnterDoors) {
        for (int i = 0; i < xSize; i++) for (int j = 0; j < ySize; j++) for (int k = 0; k < zSize; k++)
            if (blocks.func_180495_p(new BlockPos(x + i, y + j, z + k)).func_185904_a() != Material.field_151586_h) return PathNodeType.BLOCKED;
        return PathNodeType.WATER;
    }
    @Override public PathNodeType func_186330_a(IBlockAccess blocks, int x, int y, int z) { return PathNodeType.WATER; }
}
