// 1.12.2 EntityAIDoorInteract. shortcut: doors are positions (World.legacyBridgeDoor), not BlockDoor objects.
package legacybridge.v1122.net.minecraft.entity.ai;

/** A mob bumps into a door on its path: the goal holds that door until the mob has passed its middle. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityAIDoorInteract extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
    protected legacybridge.v1122.net.minecraft.entity.EntityLiving field_75356_a;
    protected legacybridge.v1122.net.minecraft.util.math.BlockPos field_179507_b;
    private boolean passed;
    private float fromX, fromZ;

    public EntityAIDoorInteract(legacybridge.v1122.net.minecraft.entity.EntityLiving entity) { field_75356_a = entity; }
    protected EntityAIDoorInteract() {}

    /** shouldExecute */
    @Override public boolean func_75250_a() {
        var e = field_75356_a;
        if (!e.field_70123_F || !(e.func_70661_as() instanceof legacybridge.v1122.net.minecraft.pathfinding.PathNavigateGround nav) || !nav.func_179686_g()) return false;
        var path = nav.field_75514_c;
        if (path == null || path.func_75879_b()) return false;
        for (int i = 0; i < Math.min(path.func_75873_e() + 2, path.func_75874_d()); i++) {
            var p = path.func_75877_a(i);
            var pos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.field_75839_a, p.field_75837_b + 1, p.field_75838_c);
            if (e.func_70092_e(pos.func_177958_n(), e.field_70163_u, pos.func_177952_p()) <= 2.25D && isDoor(pos)) { field_179507_b = pos; return true; }
        }
        var above = new legacybridge.v1122.net.minecraft.util.math.BlockPos(e).func_177984_a();
        if (!isDoor(above)) return false;
        field_179507_b = above;
        return true;
    }
    private boolean isDoor(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return field_75356_a.field_70170_p.legacyBridgeDoor(p.func_177958_n(), p.func_177956_o(), p.func_177952_p()) >= 0; }
    /** toggleDoor */
    protected void legacyBridgeToggle(boolean open) { field_75356_a.field_70170_p.legacyBridgeSetDoor(field_179507_b.func_177958_n(), field_179507_b.func_177956_o(), field_179507_b.func_177952_p(), open); }
    /** shouldContinueExecuting */
    @Override public boolean func_75253_b() { return !passed; }
    /** startExecuting */
    @Override public void func_75249_e() {
        passed = false;
        fromX = (float) (field_179507_b.func_177958_n() + 0.5 - field_75356_a.field_70165_t);
        fromZ = (float) (field_179507_b.func_177952_p() + 0.5 - field_75356_a.field_70161_v);
    }
    /** updateTask */
    @Override public void func_75246_d() {
        float x = (float) (field_179507_b.func_177958_n() + 0.5 - field_75356_a.field_70165_t), z = (float) (field_179507_b.func_177952_p() + 0.5 - field_75356_a.field_70161_v);
        if (fromX * x + fromZ * z < 0F) passed = true;
    }
}
