// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.pathfinding;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PathNavigateGround extends legacybridge.v1122.net.minecraft.pathfinding.PathNavigate {
    public PathNavigateGround(legacybridge.v1122.net.minecraft.entity.EntityLiving entity, legacybridge.v1122.net.minecraft.world.World world) { super(entity, world); }
    private boolean breakDoors, enterDoors = true, avoidsWater, canSwim; // 1.12.2's ground node processor enters doors
    @Override protected boolean legacyBridgeThroughDoor(boolean open) { return enterDoors && (open || breakDoors); }
    /** setBreakDoors */ public void func_179688_b(boolean v) { breakDoors = v; }
    /** setEnterDoors */ public void func_179691_c(boolean v) { enterDoors = v; }
    /** getEnterDoors */ public boolean func_179686_g() { return enterDoors; }
    /** setCanSwim */ public void func_179693_d(boolean v) { canSwim = v; }
    /** getCanSwim */ public boolean func_179684_h() { return canSwim; }
    /** setAvoidsWater */ public void func_179685_e(boolean v) { avoidsWater = v; }
    /** getAvoidsWater */ public boolean func_179689_e() { return avoidsWater; }
    protected legacybridge.v1122.net.minecraft.util.math.Vec3d func_75502_i() {
        return new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_75515_a.field_70165_t, field_75515_a.field_70163_u, field_75515_a.field_70161_v); // getEntityPosition
    }
    protected PathNavigateGround() {}
}
