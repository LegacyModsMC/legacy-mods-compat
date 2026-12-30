// 1.12.2's spider, for the mods' spiders that extend it (Thaumcraft's mind spider).
package legacybridge.v1122.net.minecraft.entity.monster;

import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.IEntityLivingData;
import legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes;
import legacybridge.v1122.net.minecraft.entity.ai.*;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.init.MobEffects;
import legacybridge.v1122.net.minecraft.network.datasync.DataParameter;
import legacybridge.v1122.net.minecraft.network.datasync.DataSerializers;
import legacybridge.v1122.net.minecraft.network.datasync.EntityDataManager;
import legacybridge.v1122.net.minecraft.potion.Potion;
import legacybridge.v1122.net.minecraft.potion.PotionEffect;
import legacybridge.v1122.net.minecraft.util.DamageSource;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.util.SoundEvent;
import legacybridge.v1122.net.minecraft.world.storage.loot.LootTableList;

/** shortcut: no skeleton riders */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntitySpider extends EntityMob {
    private static final DataParameter field_184729_a = EntityDataManager.func_187226_a(EntitySpider.class, DataSerializers.field_187191_a); // CLIMBING
    protected EntitySpider() {}
    public EntitySpider(legacybridge.v1122.net.minecraft.world.World world) { super(world); func_70105_a(1.4F, 0.9F); }

    /** initEntityAI */
    @Override protected void func_184651_r() {
        field_70714_bg.func_75776_a(1, new EntityAISwimming(this));
        field_70714_bg.func_75776_a(3, new EntityAILeapAtTarget(this, 0.4F));
        field_70714_bg.func_75776_a(4, new AISpiderAttack(this));
        field_70714_bg.func_75776_a(5, new EntityAIWanderAvoidWater(this, 0.8D));
        field_70714_bg.func_75776_a(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        field_70714_bg.func_75776_a(6, new EntityAILookIdle(this));
        field_70715_bh.func_75776_a(1, new EntityAIHurtByTarget(this, false));
        field_70715_bh.func_75776_a(2, new AISpiderTarget(this, EntityPlayer.class));
        field_70715_bh.func_75776_a(3, new AISpiderTarget(this, EntityIronGolem.class));
    }
    /** getMountedYOffset */
    @Override public double func_70042_X() { return field_70131_O * 0.5F; }
    /** createNavigator */
    @Override protected legacybridge.v1122.net.minecraft.pathfinding.PathNavigate func_175447_b(legacybridge.v1122.net.minecraft.world.World world) { return new legacybridge.v1122.net.minecraft.pathfinding.PathNavigateClimber(this, world); }
    /** entityInit */
    @Override protected void func_70088_a() { super.func_70088_a(); field_70180_af.func_187214_a(field_184729_a, (byte) 0); }
    /** onUpdate */
    @Override public void func_70071_h_() { super.func_70071_h_(); if (!field_70170_p.field_72995_K) func_70839_e(field_70123_F); }
    /** applyEntityAttributes */
    @Override protected void func_110147_ax() {
        super.func_110147_ax();
        func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(16.0D);
        func_110148_a(SharedMonsterAttributes.field_111263_d).func_111128_a(0.30000001192092896D);
    }
    @Override protected SoundEvent func_184639_G() { return legacyBridgeSound("entity.spider.ambient"); }
    @Override protected SoundEvent func_184601_bQ(DamageSource source) { return legacyBridgeSound("entity.spider.hurt"); }
    @Override protected SoundEvent func_184615_bR() { return legacyBridgeSound("entity.spider.death"); }
    /** getLootTable */
    @Override protected ResourceLocation func_184647_J() { return LootTableList.field_186435_q; }
    /** dropLoot: what 1.12.2's own spider table gave (that JSON isn't here): string, and an eye from a player's kill */
    @Override protected void func_184610_a(boolean byPlayer, int looting, DamageSource source) {
        if (func_184647_J() != LootTableList.field_186435_q) { super.func_184610_a(byPlayer, looting, source); return; }
        int string = field_70146_Z.nextInt(3) + (looting > 0 ? Math.round(field_70146_Z.nextFloat() * looting) : 0);
        if (string > 0) func_145779_a(Items.field_151007_F, string);
        int eyes = byPlayer ? field_70146_Z.nextInt(3) - 1 + (looting > 0 ? Math.round(field_70146_Z.nextFloat() * looting) : 0) : 0;
        if (eyes > 0) func_145779_a(Items.field_151070_bp, eyes);
    }
    /** isOnLadder: walls are its ladders */
    @Override public boolean func_70617_f_() { return func_70841_p(); }
    /** setInWeb: webs don't hold it */
    @Override public void func_70110_aj() {}
    /** getCreatureAttribute */
    @Override public legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute func_70668_bt() { return legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute.ARTHROPOD; }
    /** isPotionApplicable: not poison */
    @Override public boolean func_70687_e(PotionEffect effect) { return effect.func_188419_a() != MobEffects.field_76436_u && super.func_70687_e(effect); }
    /** isBesideClimbableBlock */
    public boolean func_70841_p() { return ((Byte) field_70180_af.func_187225_a(field_184729_a) & 1) != 0; }
    /** setBesideClimbableBlock */
    public void func_70839_e(boolean climbing) {
        byte b = (Byte) field_70180_af.func_187225_a(field_184729_a);
        field_70180_af.func_187227_b(field_184729_a, (byte) (climbing ? b | 1 : b & -2));
    }
    /** onInitialSpawn: on hard, now and then one with an effect for good */
    @Override public IEntityLivingData func_180482_a(legacybridge.v1122.net.minecraft.world.DifficultyInstance difficulty, IEntityLivingData data) {
        data = super.func_180482_a(difficulty, data);
        if (data == null) {
            var group = new GroupData();
            data = group;
            if (field_70170_p.func_175659_aa() == legacybridge.v1122.net.minecraft.world.EnumDifficulty.HARD && field_70146_Z.nextFloat() < 0.1F * difficulty.func_180170_c()) group.func_111104_a(field_70146_Z);
        }
        if (data instanceof GroupData g && g.field_188478_a != null) func_70690_d(new PotionEffect(g.field_188478_a, Integer.MAX_VALUE));
        return data;
    }
    /** getEyeHeight */
    @Override public float func_70047_e() { return 0.65F; }

    /** In daylight it loses interest. */
    static class AISpiderAttack extends EntityAIAttackMelee {
        public AISpiderAttack(EntitySpider spider) { super(spider, 1.0D, true); }
        @Override public boolean func_75253_b() {
            if (field_75441_b.func_70013_c() >= 0.5F && field_75441_b.func_70681_au().nextInt(100) == 0) { field_75441_b.func_70624_b(null); return false; }
            return super.func_75253_b();
        }
        @Override protected double func_179512_a(EntityLivingBase target) { return 4.0F + target.field_70130_N; }
    }
    static class AISpiderTarget extends EntityAINearestAttackableTarget {
        public AISpiderTarget(EntitySpider spider, Class target) { super(spider, target, true); }
        @Override public boolean func_75250_a() { return field_75299_d.func_70013_c() < 0.5F && super.func_75250_a(); }
    }
    public static class GroupData implements IEntityLivingData {
        public Potion field_188478_a; // effect
        public GroupData() {}
        /** setRandomEffect */
        public void func_111104_a(java.util.Random rand) {
            int i = rand.nextInt(5);
            field_188478_a = i <= 1 ? MobEffects.field_76424_c : i <= 2 ? MobEffects.field_76420_g : i <= 3 ? MobEffects.field_76428_l : MobEffects.field_76441_p;
        }
    }
}
