// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DamageSource {
    // 1.12.2's damage sources: a name and the flags armour code reads (table from the 1.12.2 client jar)
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76372_a = new DamageSource("inFire").func_76361_j();             // IN_FIRE
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_180137_b = new DamageSource("lightningBolt");                    // LIGHTNING_BOLT
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76370_b = new DamageSource("onFire").func_76348_h().func_76361_j(); // ON_FIRE
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76371_c = new DamageSource("lava").func_76361_j();               // LAVA
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_190095_e = new DamageSource("hotFloor").func_76361_j();         // HOT_FLOOR
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76368_d = new DamageSource("inWall").func_76348_h();            // IN_WALL
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_191291_g = new DamageSource("cramming").func_76348_h();         // CRAMMING
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76369_e = new DamageSource("drown").func_76348_h();             // DROWN
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76366_f = new DamageSource("starve").func_76348_h().func_151518_m(); // STARVE
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76367_g = new DamageSource("cactus");                           // CACTUS
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76379_h = new DamageSource("fall").func_76348_h();              // FALL
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_188406_j = new DamageSource("flyIntoWall").func_76348_h();      // FLY_INTO_WALL
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76380_i = new DamageSource("outOfWorld").func_76348_h().func_76359_i(); // OUT_OF_WORLD
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76377_j = new DamageSource("generic").func_76348_h();           // GENERIC
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_76376_m = new DamageSource("magic").func_76348_h().func_82726_p(); // MAGIC
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_82727_n = new DamageSource("wither").func_76348_h();            // WITHER
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_82728_o = new DamageSource("anvil");                            // ANVIL
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_82729_p = new DamageSource("fallingBlock");                     // FALLING_BLOCK
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_188407_q = new DamageSource("dragonBreath").func_76348_h();     // DRAGON_BREATH
    public static legacybridge.v1122.net.minecraft.util.DamageSource field_191552_t = new DamageSource("fireworks").func_94540_d();        // FIREWORKS

    public java.lang.String field_76373_n; // damageType
    private boolean bypassesArmor, absolute, creative, fire, projectile, explosion, magic;

    public DamageSource(java.lang.String type) { field_76373_n = type; }
    protected DamageSource() { this("generic"); }

    /** causePlayerDamage */
    public static legacybridge.v1122.net.minecraft.util.DamageSource func_76365_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return new legacybridge.v1122.net.minecraft.util.EntityDamageSource("player", player); }
    /** causeExplosionDamage. shortcut: the explosion's placer isn't kept (no attacker) */
    public static legacybridge.v1122.net.minecraft.util.DamageSource func_94539_a(legacybridge.v1122.net.minecraft.world.Explosion explosion) { return new DamageSource("explosion").func_94540_d(); }

    /** setProjectile */ public legacybridge.v1122.net.minecraft.util.DamageSource func_76349_b() { projectile = true; return this; }
    /** setExplosion */ public legacybridge.v1122.net.minecraft.util.DamageSource func_94540_d() { explosion = true; return this; }
    /** setDamageBypassesArmor */ public legacybridge.v1122.net.minecraft.util.DamageSource func_76348_h() { bypassesArmor = true; return this; }
    /** setDamageAllowedInCreativeMode */ public legacybridge.v1122.net.minecraft.util.DamageSource func_76359_i() { creative = true; return this; }
    /** setDamageIsAbsolute */ public legacybridge.v1122.net.minecraft.util.DamageSource func_151518_m() { absolute = true; bypassesArmor = true; return this; }
    /** setFireDamage */ public legacybridge.v1122.net.minecraft.util.DamageSource func_76361_j() { fire = true; return this; }
    /** setMagicDamage */ public legacybridge.v1122.net.minecraft.util.DamageSource func_82726_p() { magic = true; return this; }

    /** isUnblockable */ public boolean func_76363_c() { return bypassesArmor; }
    /** isDamageAbsolute */ public boolean func_151517_h() { return absolute; }
    /** canHarmInCreative */ public boolean func_76357_e() { return creative; }
    /** isFireDamage */ public boolean func_76347_k() { return fire; }
    /** isProjectile */ public boolean func_76352_a() { return projectile; }
    /** isExplosion */ public boolean func_94541_c() { return explosion; }
    /** isMagicDamage */ public boolean func_82725_o() { return magic; }
    /** getDamageType */ public java.lang.String func_76355_l() { return field_76373_n; }
    /** getTrueSource */ public legacybridge.v1122.net.minecraft.entity.Entity func_76346_g() { return null; }
    /** getImmediateSource */ public legacybridge.v1122.net.minecraft.entity.Entity func_76364_f() { return func_76346_g(); }
    // ---- added by tools/stubgen --merge
    /** causeMobDamage */
    public static legacybridge.v1122.net.minecraft.util.DamageSource func_76358_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase mob) { return new legacybridge.v1122.net.minecraft.util.EntityDamageSource("mob", mob); }
    /** causeThornsDamage */
    public static legacybridge.v1122.net.minecraft.util.DamageSource func_92087_a(legacybridge.v1122.net.minecraft.entity.Entity source) { return new legacybridge.v1122.net.minecraft.util.EntityDamageSource("thorns", source).func_180138_v().func_82726_p(); }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_188404_v() {
        legacybridge.facade.Stub.hit("DamageSource.func_188404_v()Lnet/minecraft/util/math/Vec3d;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    /** causeThrownDamage */
    public static legacybridge.v1122.net.minecraft.util.DamageSource func_76356_a(legacybridge.v1122.net.minecraft.entity.Entity source, legacybridge.v1122.net.minecraft.entity.Entity indirect) { return new legacybridge.v1122.net.minecraft.util.EntityDamageSourceIndirect("thrown", source, indirect).func_76349_b(); }
    /** causeIndirectMagicDamage */
    public static legacybridge.v1122.net.minecraft.util.DamageSource func_76354_b(legacybridge.v1122.net.minecraft.entity.Entity source, legacybridge.v1122.net.minecraft.entity.Entity indirect) { return new legacybridge.v1122.net.minecraft.util.EntityDamageSourceIndirect("indirectMagic", source, indirect).func_76348_h().func_82726_p(); }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.DamageSource func_188403_a(legacybridge.v1122.net.minecraft.entity.Entity p0, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p1) {
        return func_76356_a(p0, p1); // causeThrownDamage: "thrown", a projectile
    }
    /** isCreativePlayer */
    public boolean func_180136_u() { return func_76346_g() instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.field_71075_bZ.field_75098_d; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.DamageSource func_76351_m() {
        legacybridge.facade.Stub.hit("DamageSource.func_76351_m()Lnet/minecraft/util/DamageSource;");
        return this;
    }
}
