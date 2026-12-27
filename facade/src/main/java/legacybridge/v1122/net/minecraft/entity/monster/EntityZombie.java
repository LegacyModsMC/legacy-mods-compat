// 1.12.2's zombie, for the mods' zombies that extend it (Thaumcraft's angry, furious and inhabited ones).
package legacybridge.v1122.net.minecraft.entity.monster;

import legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes;
import legacybridge.v1122.net.minecraft.entity.ai.*;
import legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttribute;
import legacybridge.v1122.net.minecraft.entity.ai.attributes.RangedAttribute;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.util.DamageSource;
import legacybridge.v1122.net.minecraft.util.SoundEvent;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

/** shortcut: no children, reinforcements, door breaking, picked-up gear or villager conversion; add them if a mod's zombie needs one. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityZombie extends EntityMob {
    /** SPAWN_REINFORCEMENTS_CHANCE */
    public static IAttribute field_110186_bp = new RangedAttribute(null, "zombie.spawnReinforcements", 0.0D, 0.0D, 1.0D).func_111117_a("Spawn Reinforcements Chance");
    protected EntityZombie() {}
    public EntityZombie(legacybridge.v1122.net.minecraft.world.World world) { super(world); func_70105_a(0.6F, 1.95F); }

    /** initEntityAI */
    @Override protected void func_184651_r() {
        field_70714_bg.func_75776_a(0, new EntityAISwimming(this));
        field_70714_bg.func_75776_a(2, new EntityAIAttackMelee(this, 1.0D, false));
        field_70714_bg.func_75776_a(5, new EntityAIMoveTowardsRestriction(this, 1.0D));
        field_70714_bg.func_75776_a(7, new EntityAIWanderAvoidWater(this, 1.0D));
        field_70714_bg.func_75776_a(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        field_70714_bg.func_75776_a(8, new EntityAILookIdle(this));
        field_70715_bh.func_75776_a(1, new EntityAIHurtByTarget(this, true, EntityPigZombie.class));
        field_70715_bh.func_75776_a(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, true));
        field_70715_bh.func_75776_a(3, new EntityAINearestAttackableTarget(this, legacybridge.v1122.net.minecraft.entity.passive.EntityVillager.class, false));
        field_70715_bh.func_75776_a(3, new EntityAINearestAttackableTarget(this, EntityIronGolem.class, true));
    }
    /** applyEntityAttributes */
    @Override protected void func_110147_ax() {
        super.func_110147_ax();
        func_110148_a(SharedMonsterAttributes.field_111265_b).func_111128_a(35.0D);
        func_110148_a(SharedMonsterAttributes.field_111263_d).func_111128_a(0.23000000417232513D);
        func_110148_a(SharedMonsterAttributes.field_111264_e).func_111128_a(3.0D);
        func_110148_a(SharedMonsterAttributes.field_188791_g).func_111128_a(2.0D);
    }
    /** onLivingUpdate: daylight burns it */
    @Override public void func_70636_d() {
        if (!field_70170_p.field_72995_K) {
            float light = func_70013_c();
            if (field_70170_p.func_72935_r() && light > 0.5F && field_70146_Z.nextFloat() * 30.0F < (light - 0.4F) * 2.0F
                    && field_70170_p.func_175678_i(new BlockPos(field_70165_t, (double) Math.round(field_70163_u), field_70161_v))
                    && func_184582_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.HEAD).func_190926_b()) func_70015_d(8);
        }
        super.func_70636_d();
    }
    /** isArmsRaised. shortcut: server side only (the target isn't sent to clients) */
    public boolean func_184734_db() { return func_70638_az() != null; }
    @Override protected SoundEvent func_184639_G() { return legacyBridgeSound("entity.zombie.ambient"); }
    @Override protected SoundEvent func_184601_bQ(DamageSource source) { return legacyBridgeSound("entity.zombie.hurt"); }
    @Override protected SoundEvent func_184615_bR() { return legacyBridgeSound("entity.zombie.death"); }
    /** dropLoot: what 1.12.2's own zombie table gave (that JSON isn't here): rotten flesh, now and then an iron ingot, carrot or potato */
    @Override protected void func_184610_a(boolean byPlayer, int looting, DamageSource source) {
        int flesh = field_70146_Z.nextInt(3) + (looting > 0 ? Math.round(field_70146_Z.nextFloat() * looting) : 0);
        if (flesh > 0) func_145779_a(Items.field_151078_bh, flesh);
        if (byPlayer && field_70146_Z.nextFloat() < 0.025F + 0.01F * looting) func_145779_a(switch (field_70146_Z.nextInt(3)) { case 0 -> Items.field_151042_j; case 1 -> Items.field_151172_bF; default -> Items.field_151174_bG; }, 1);
    }
    /** onKillEntity */
    public void func_70074_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase killed) {}
    /** multiplySize */
    protected void func_146069_a(float by) { func_70105_a(field_70130_N * by, field_70131_O * by); }
    /** getCreatureAttribute */
    @Override public legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute func_70668_bt() { return legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute.UNDEAD; }
}
