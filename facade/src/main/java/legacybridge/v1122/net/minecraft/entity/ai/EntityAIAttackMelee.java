// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIAttackMelee extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
    protected legacybridge.v1122.net.minecraft.entity.EntityCreature field_75441_b; // attacker
    public int field_75439_d; // attackTick
    private final double speed;
    private final boolean longMemory;
    public EntityAIAttackMelee(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed, boolean useLongMemory) { field_75441_b = creature; this.speed = speed; this.longMemory = useLongMemory; func_75248_a(3); }
    protected EntityAIAttackMelee() { this(null, 1.0, false); }
    @Override public boolean func_75250_a() { var t = field_75441_b.func_70638_az(); return t != null && t.func_70089_S(); }
    @Override public boolean func_75253_b() { var t = field_75441_b.func_70638_az(); return t != null && t.func_70089_S(); }
    @Override public void func_75249_e() { field_75439_d = 0; }
    @Override public void func_75251_c() { field_75441_b.func_70661_as().func_75499_g(); }
    @Override public void func_75246_d() {
        var t = field_75441_b.func_70638_az();
        if (t == null) return;
        field_75441_b.func_70671_ap().func_75651_a(t, 30F, 30F);
        field_75441_b.func_70661_as().func_75497_a(t, speed);
        field_75439_d = Math.max(field_75439_d - 1, 0);
        func_190102_a(t, field_75441_b.func_70068_e(t));
    }
    /** checkAndPerformAttack: in reach and ready, swing and hit */
    protected void func_190102_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase target, double distSq) {
        if (distSq <= func_179512_a(target) && field_75439_d <= 0) {
            field_75439_d = 20;
            field_75441_b.func_184609_a(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
            field_75441_b.func_70652_k(target);
        }
    }
    /** getAttackReachSqr */
    protected double func_179512_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase target) { return field_75441_b.field_70130_N * 2.0F * field_75441_b.field_70130_N * 2.0F + target.field_70130_N; }
}
