// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.passive;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityAnimal extends legacybridge.v1122.net.minecraft.entity.EntityAgeable implements legacybridge.v1122.net.minecraft.entity.passive.IAnimals {
    protected EntityAnimal() {}
    public EntityAnimal(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
    protected legacybridge.v1122.net.minecraft.block.Block field_175506_bl = legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c; // spawnableBlock: grass, unless the mod's animal says otherwise
    /** getCanSpawnHere: on its own ground, in the light */
    @Override public boolean func_70601_bi() {
        var feet = legacyBridgeFeet();
        return field_70170_p.func_180495_p(feet.func_177977_b()).func_177230_c() == field_175506_bl && field_70170_p.func_175699_k(feet) > 8 && super.func_70601_bi();
    }
    // ---- love mode and breeding, as 1.12.2 (D21: mob AI). shortcut: no breeding stats or XP
    public int field_70881_d;            // inLove: ticks left
    private java.util.UUID field_146084_br; // playerInLove
    @Override public void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { super.func_70014_b(nbt); nbt.func_74768_a("InLove", field_70881_d); if (field_146084_br != null) nbt.func_186854_a("LoveCause", field_146084_br); }
    @Override public void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { super.func_70037_a(nbt); field_70881_d = nbt.func_74762_e("InLove"); field_146084_br = nbt.func_186855_b("LoveCause") ? nbt.func_186857_a("LoveCause") : null; }
    /** getExperiencePoints */
    @Override protected int func_70693_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return 1 + field_70146_Z.nextInt(3); }
    /** canDespawn: animals stay (so a saddled or tamed mount is never lost), as 1.12.2 */
    @Override protected boolean func_70692_ba() { return false; }
    /** onLivingUpdate: love wears off */
    @Override public void func_70636_d() {
        super.func_70636_d();
        if (func_70874_b() != 0) field_70881_d = 0;
        if (field_70881_d > 0) --field_70881_d;
    }
    /** attackEntityFrom: a hit ends love mode */
    @Override public boolean func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource source, float amount) {
        if (func_180431_b(source)) return false;
        field_70881_d = 0;
        return super.func_70097_a(source, amount);
    }
    /** isBreedingItem: wheat */
    public boolean func_70877_b(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return stack != null && !stack.func_190926_b() && stack.func_77973_b() == legacybridge.v1122.net.minecraft.init.Items.field_151015_O; }
    /** processInteract: feeding the breeding item puts an adult in love mode (or ages a baby) */
    @Override public boolean func_184645_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) {
        var stack = player.func_184586_b(hand);
        if (!func_70877_b(stack)) return super.func_184645_a(player, hand);
        if (func_70874_b() == 0 && field_70881_d <= 0) { consume(player, stack); func_146082_f(player); return true; }
        if (func_70631_g_()) { consume(player, stack); func_70873_a(func_70874_b() + (int) (-func_70874_b() / 20 * 0.1F)); return true; } // ageUp, as 1.12.2 (seconds * 10%)
        return super.func_184645_a(player, hand);
    }
    /** consumeItemFromStack */
    protected void consume(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.item.ItemStack stack) { if (!player.func_184812_l_()) stack.func_190918_g(1); }
    /** setInLove */
    public void func_146082_f(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { field_70881_d = 600; if (player != null) field_146084_br = player.func_110124_au(); field_70170_p.func_72960_a(this, (byte) 18); }
    /** handleStatusUpdate: 18 = the hearts of love mode */
    @Override public void func_70103_a(byte state) {
        if (state != 18) { super.func_70103_a(state); return; }
        for (int i = 0; i < 7; i++) field_70170_p.func_175688_a(legacybridge.v1122.net.minecraft.util.EnumParticleTypes.HEART, field_70165_t + field_70146_Z.nextFloat() * field_70130_N * 2.0F - field_70130_N,
                field_70163_u + 0.5D + field_70146_Z.nextFloat() * field_70131_O, field_70161_v + field_70146_Z.nextFloat() * field_70130_N * 2.0F - field_70130_N,
                field_70146_Z.nextGaussian() * 0.02D, field_70146_Z.nextGaussian() * 0.02D, field_70146_Z.nextGaussian() * 0.02D, new int[0]);
    }
    /** isInLove */
    public boolean func_70880_s() { return field_70881_d > 0; }
    /** Who fed the real animal this one stands in for. */
    public void legacyBridgeLoveCause(java.util.UUID player) { field_146084_br = player; }
    /** resetInLove */
    public void func_70875_t() { field_70881_d = 0; }
    /** canMateWith: another animal of the same class, both in love */
    public boolean func_70878_b(EntityAnimal other) { return other != this && other.getClass() == getClass() && func_70880_s() && other.func_70880_s(); }
    // ---- added by tools/stubgen --merge
    public float func_180484_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) {
        return field_70170_p.func_180495_p(p0.func_177977_b()).func_177230_c() == field_175506_bl ? 10F : field_70170_p.func_175724_o(p0) - 0.5F; // grass, else the light
    }
    // ---- added by tools/stubgen --merge
    /** getLoveCause: the player who fed it, while in this world */
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP func_191993_do() {
        return field_146084_br != null && field_70170_p.func_152378_a(field_146084_br) instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p ? p : null;
    }
}
