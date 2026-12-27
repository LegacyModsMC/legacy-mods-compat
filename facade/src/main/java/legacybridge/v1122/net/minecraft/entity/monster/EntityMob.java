// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.monster;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityMob extends legacybridge.v1122.net.minecraft.entity.EntityCreature implements legacybridge.v1122.net.minecraft.entity.monster.IMob {
    protected EntityMob() {}
    public EntityMob(legacybridge.v1122.net.minecraft.world.World world) { super(world); field_70728_aV = 5; }
    /** onLivingUpdate: its arm swings */
    @Override public void func_70636_d() { func_82168_bl(); super.func_70636_d(); }
    // ---- added by tools/stubgen --merge
    protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184601_bQ(legacybridge.v1122.net.minecraft.util.DamageSource p0) { return legacyBridgeSound("entity.hostile.hurt"); }
    protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184615_bR() { return legacyBridgeSound("entity.hostile.death"); }
    /** attackEntityAsMob: the attack damage attribute as a mob's hit. shortcut: no knockback, enchantments or fire */
    public boolean func_70652_k(legacybridge.v1122.net.minecraft.entity.Entity target) {
        return target.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.func_76358_a(this), (float) func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111264_e).func_111126_e());
    }
    /** isValidLightLevel: the more sky light and light, the rarer; a thunderstorm darkens the sky by 10 */
    protected boolean func_70814_o() {
        var feet = legacyBridgeFeet();
        int sky = field_70170_p.func_175642_b(legacybridge.v1122.net.minecraft.world.EnumSkyBlock.SKY, feet);
        if (sky > field_70146_Z.nextInt(32)) return false;
        int light = field_70170_p.func_72911_I() ? Math.max(sky - 10, field_70170_p.func_175642_b(legacybridge.v1122.net.minecraft.world.EnumSkyBlock.BLOCK, feet)) : field_70170_p.func_175671_l(feet);
        return light <= field_70146_Z.nextInt(8);
    }
    /** getCanSpawnHere: not in peaceful, and in the dark */
    @Override public boolean func_70601_bi() { return field_70170_p.func_175659_aa() != legacybridge.v1122.net.minecraft.world.EnumDifficulty.PEACEFUL && func_70814_o() && super.func_70601_bi(); }
    /** canDropLoot */
    protected boolean func_146066_aG() { return true; }
    // ---- added by tools/stubgen --merge
    public float func_180484_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) {
        return 0.5F - field_70170_p.func_175724_o(p0); // the dark
    }
}
