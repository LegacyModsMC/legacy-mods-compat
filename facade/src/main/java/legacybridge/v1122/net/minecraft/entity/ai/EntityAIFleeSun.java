package legacybridge.v1122.net.minecraft.entity.ai;

/** A mob burning in the daylight runs for a dark spot nearby. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIFleeSun extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityCreature mob;
    private final double speed;
    private legacybridge.v1122.net.minecraft.util.math.BlockPos shade;
    public EntityAIFleeSun(legacybridge.v1122.net.minecraft.entity.EntityCreature mob, double speed) { this.mob = mob; this.speed = speed; func_75248_a(1); }
    @Override public boolean func_75250_a() {
        var world = mob.field_70170_p;
        if (!world.func_72935_r() || !mob.func_70027_ad() || !world.func_175678_i(mob.func_180425_c()) || !mob.func_184582_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.HEAD).func_190926_b()) return false;
        var r = mob.func_70681_au();
        for (int i = 0; i < 10; i++) {
            var p = mob.func_180425_c().func_177982_a(r.nextInt(20) - 10, r.nextInt(6) - 3, r.nextInt(20) - 10);
            if (!world.func_175678_i(p) && mob.func_180484_a(p) < 0F) { shade = p; return true; }
        }
        return false;
    }
    @Override public boolean func_75253_b() { return !mob.func_70661_as().func_75500_f(); }
    @Override public void func_75249_e() { mob.func_70661_as().func_75492_a(shade.func_177958_n(), shade.func_177956_o(), shade.func_177952_p(), speed); }
}
