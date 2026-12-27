// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (slime-like mobs: the Aether's Zephyr and Sentry).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIFindEntityNearestPlayer extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
    private legacybridge.v1122.net.minecraft.entity.EntityLiving mob;
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer found;
    public EntityAIFindEntityNearestPlayer(legacybridge.v1122.net.minecraft.entity.EntityLiving p0) { mob = p0; }
    protected EntityAIFindEntityNearestPlayer() {}
    private double range() { return mob.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111265_b).func_111126_e(); }
    /** shouldExecute: the nearest player that can be hurt, within the follow range and 4 blocks up or down */
    @Override public boolean func_75250_a() {
        found = mob.field_70170_p.func_184142_a(mob, range(), 4D);
        return found != null;
    }
    @Override public void func_75249_e() { mob.func_70624_b(found); }
    /** shouldContinueExecuting */
    @Override public boolean func_75253_b() {
        legacybridge.v1122.net.minecraft.entity.EntityLivingBase t = mob.func_70638_az();
        if (t == null || !t.func_70089_S() || t instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.field_71075_bZ.field_75102_a) return false;
        double r = range();
        return mob.func_70068_e(t) <= r * r;
    }
    @Override public void func_75251_c() { mob.func_70624_b(null); }
}
