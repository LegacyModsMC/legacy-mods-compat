// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityAITarget extends EntityAIBase {
    public legacybridge.v1122.net.minecraft.entity.EntityCreature field_75299_d; // taskOwner
    public boolean field_75297_f; // shouldCheckSight
    private final boolean nearbyOnly;
    private int targetSearchStatus, targetSearchDelay;
    private int targetUnseenTicks;
    public legacybridge.v1122.net.minecraft.entity.EntityLivingBase field_188509_g; // target
    public int field_188510_h; // unseenMemoryTicks
    public EntityAITarget(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, boolean checkSight) { this(creature, checkSight, false); }
    public EntityAITarget(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, boolean checkSight, boolean nearbyOnly) { field_75299_d = creature; field_75297_f = checkSight; this.nearbyOnly = nearbyOnly; field_188510_h = 60; }
    protected EntityAITarget() { this(null, false, false); }
    /** shouldContinueExecuting */
    @Override public boolean func_75253_b() {
        var t = field_75299_d.func_70638_az();
        if (t == null) t = field_188509_g;
        if (t == null || !t.func_70089_S()) return false;
        double d = func_111175_f();
        if (field_75299_d.func_70068_e(t) > d * d) return false;
        if (field_75297_f) { if (field_75299_d.func_70635_at().func_75522_a(t)) targetUnseenTicks = 0; else if (++targetUnseenTicks > field_188510_h) return false; }
        field_75299_d.func_70624_b(t);
        return true;
    }
    /** getTargetDistance: the follow range attribute (32 when the mod has not set one) */
    protected double func_111175_f() {
        var a = field_75299_d.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111265_b);
        return a == null ? 16D : a.func_111126_e();
    }
    @Override public void func_75249_e() { targetSearchStatus = 0; targetSearchDelay = 0; targetUnseenTicks = 0; }
    @Override public void func_75251_c() { field_75299_d.func_70624_b(null); field_188509_g = null; }
    /** isSuitableTarget */
    public static boolean func_179445_a(legacybridge.v1122.net.minecraft.entity.EntityLiving attacker, legacybridge.v1122.net.minecraft.entity.EntityLivingBase target, boolean ignoreInvulnerability, boolean checkSight) {
        if (target == null || target == attacker || !target.func_70089_S()) return false;
        if (!attacker.func_70686_a(target.getClass()) || attacker.func_184191_r(target)) return false;
        var owner = attacker instanceof legacybridge.v1122.net.minecraft.entity.IEntityOwnable o ? o.func_184753_b() : null;
        if (owner != null) {
            if (target instanceof legacybridge.v1122.net.minecraft.entity.IEntityOwnable t && owner.equals(t.func_184753_b())) return false;
            if (target == ((legacybridge.v1122.net.minecraft.entity.IEntityOwnable) attacker).func_70902_q()) return false;
        } else if (!ignoreInvulnerability && target instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.field_71075_bZ.field_75102_a) return false; // creative: disableDamage
        return !checkSight || attacker.func_70635_at().func_75522_a(target);
    }
    /** isSuitableTarget (instance) */
    protected boolean func_75296_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase target, boolean ignoreInvulnerability) {
        if (!func_179445_a(field_75299_d, target, ignoreInvulnerability, field_75297_f)) return false;
        if (nearbyOnly && field_75299_d.func_70068_e(target) > 16D * 16D) return false; // shortcut: 1.12.2 path-finds to the target
        return true;
    }
}
