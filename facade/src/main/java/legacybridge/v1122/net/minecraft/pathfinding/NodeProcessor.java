// Started as a GENERATED STUB (tools/stubgen); hand-implemented: a mod's own idea of where its mob can go, asked by PathFinder.
package legacybridge.v1122.net.minecraft.pathfinding;

import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.world.IBlockAccess;

public abstract class NodeProcessor {
    public IBlockAccess field_176169_a; // blockaccess
    public EntityLiving field_186326_b; // entity
    public int field_176168_c, field_176165_d, field_176166_e; // entitySizeX, Y, Z
    private final java.util.HashMap<Long, PathPoint> points = new java.util.HashMap<>();
    private boolean enterDoors, breakDoors, swim;

    /** init: a search starts */
    public void func_186315_a(IBlockAccess blocks, EntityLiving mob) {
        field_176169_a = blocks;
        field_186326_b = mob;
        points.clear();
        field_176168_c = field_176166_e = (int) Math.floor(mob.field_70130_N + 1F);
        field_176165_d = (int) Math.floor(mob.field_70131_O + 1F);
    }
    /** postProcess: the search is over */
    public void func_176163_a() { field_176169_a = null; field_186326_b = null; }
    /** openPoint: the one point of this search at that block */
    protected PathPoint func_176159_a(int x, int y, int z) {
        return points.computeIfAbsent((long) (x & 0x3FFFFFF) << 38 | (long) (z & 0x3FFFFFF) << 12 | y & 0xFFF, k -> new PathPoint(x, y, z));
    }
    /** getStart */
    public abstract PathPoint func_186318_b();
    /** getPathPointToCoords */
    public abstract PathPoint func_186325_a(double x, double y, double z);
    /** findPathOptions: fills in the points one step from {@code from}, returns how many */
    public abstract int func_186320_a(PathPoint[] options, PathPoint from, PathPoint target, float maxDistance);
    /** getPathNodeType, for a mob of that size */
    public abstract PathNodeType func_186319_a(IBlockAccess blocks, int x, int y, int z, EntityLiving mob, int xSize, int ySize, int zSize, boolean canBreakDoors, boolean canEnterDoors);
    /** getPathNodeType */
    public abstract PathNodeType func_186330_a(IBlockAccess blocks, int x, int y, int z);
    /** setCanEnterDoors */ public void func_186317_a(boolean v) { enterDoors = v; }
    /** setCanOpenDoors */ public void func_186321_b(boolean v) { breakDoors = v; }
    /** setCanSwim */ public void func_186316_c(boolean v) { swim = v; }
    /** getCanEnterDoors */ public boolean func_186323_c() { return enterDoors; }
    /** getCanOpenDoors */ public boolean func_186324_d() { return breakDoors; }
    /** getCanSwim */ public boolean func_186322_e() { return swim; }
}
