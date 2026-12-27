// Hand-written to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

/** Follows the closest player (within 10) holding one of its tempting items, stopping 2.5 blocks away; waits 5 seconds after.
 * shortcut: scaredByPlayerMovement is ignored (the mob never startles) */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAITempt extends EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityCreature field_75284_a; // temptedEntity
    private final double field_75282_b; // speed
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer field_75289_h; // temptingPlayer
    private int field_75290_i; // delayTemptCounter
    private boolean field_75287_j; // isRunning
    private final java.util.Set field_151484_k; // temptItem
    private final boolean field_75286_m; // scaredByPlayerMovement
    public EntityAITempt(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed, legacybridge.v1122.net.minecraft.item.Item item, boolean scared) { this(creature, speed, scared, java.util.Collections.singleton(item)); }
    public EntityAITempt(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed, boolean scared, java.util.Set items) {
        field_75284_a = creature; field_75282_b = speed; field_151484_k = items; field_75286_m = scared; func_75248_a(3);
    }
    @Override public boolean func_75250_a() {
        if (field_75290_i > 0) { --field_75290_i; return false; }
        field_75289_h = field_75284_a.field_70170_p.func_72890_a(field_75284_a, 10.0D);
        return field_75289_h != null && (func_188508_a(field_75289_h.func_184614_ca()) || func_188508_a(field_75289_h.func_184592_cb()));
    }
    /** isTempting */
    protected boolean func_188508_a(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return stack != null && !stack.func_190926_b() && field_151484_k.contains(stack.func_77973_b()); }
    @Override public boolean func_75253_b() { return func_75250_a(); }
    @Override public void func_75249_e() { field_75287_j = true; }
    @Override public void func_75251_c() { field_75289_h = null; field_75284_a.func_70661_as().func_75499_g(); field_75290_i = 100; field_75287_j = false; }
    @Override public void func_75246_d() {
        field_75284_a.func_70671_ap().func_75651_a(field_75289_h, (float) (field_75284_a.func_70646_bf() + 20), (float) field_75284_a.func_70646_bf());
        if (field_75284_a.func_70068_e(field_75289_h) < 6.25D) field_75284_a.func_70661_as().func_75499_g();
        else field_75284_a.func_70661_as().func_75497_a(field_75289_h, field_75282_b);
    }
    /** isRunning */
    public boolean func_75277_f() { return field_75287_j; }
}
