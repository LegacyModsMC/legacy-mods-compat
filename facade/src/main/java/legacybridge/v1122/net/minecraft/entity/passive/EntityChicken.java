// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.passive;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityChicken extends legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal {
    protected EntityChicken() {}
    public EntityChicken(legacybridge.v1122.net.minecraft.world.World world) { super(world); func_70105_a(0.4F, 0.7F); field_70887_j = field_70146_Z.nextInt(6000) + 6000; }
    // ---- 1.12.2's chicken: its goals, attributes and seeds (D21: mob AI). shortcut: no vanilla egg laying
    /** initEntityAI */
    @Override protected void func_184651_r() {
        field_70714_bg.func_75776_a(0, new legacybridge.v1122.net.minecraft.entity.ai.EntityAISwimming(this));
        field_70714_bg.func_75776_a(1, new legacybridge.v1122.net.minecraft.entity.ai.EntityAIPanic(this, 1.4D));
        field_70714_bg.func_75776_a(2, new legacybridge.v1122.net.minecraft.entity.ai.EntityAIMate(this, 1.0D));
        field_70714_bg.func_75776_a(3, new legacybridge.v1122.net.minecraft.entity.ai.EntityAITempt(this, 1.0D, false, new SeedSet()));
        field_70714_bg.func_75776_a(4, new legacybridge.v1122.net.minecraft.entity.ai.EntityAIFollowParent(this, 1.1D));
        field_70714_bg.func_75776_a(5, new legacybridge.v1122.net.minecraft.entity.ai.EntityAIWanderAvoidWater(this, 1.0D));
        field_70714_bg.func_75776_a(6, new legacybridge.v1122.net.minecraft.entity.ai.EntityAIWatchClosest(this, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class, 6.0F));
        field_70714_bg.func_75776_a(7, new legacybridge.v1122.net.minecraft.entity.ai.EntityAILookIdle(this));
    }
    /** onLivingUpdate: the wings flap off the ground and slow the fall */
    @Override public void func_70636_d() {
        super.func_70636_d();
        field_70888_h = field_70886_e; // oFlap
        field_70884_g = field_70883_f; // oFlapSpeed
        field_70883_f = Math.max(0.0F, Math.min(1.0F, field_70883_f + (field_70122_E ? -1 : 4) * 0.3F)); // destPos
        if (!field_70122_E && field_70889_i < 1.0F) field_70889_i = 1.0F; // wingRotDelta
        field_70889_i *= 0.9F;
        if (!field_70122_E && field_70181_x < 0.0D) field_70181_x *= 0.6D;
        field_70886_e += field_70889_i * 2.0F; // wingRotation
    }
    /** fall: never hurt */
    @Override public void func_180430_e(float distance, float multiplier) {}
    /** applyEntityAttributes: 4 health, speed 0.25 */
    @Override protected void func_110147_ax() {
        super.func_110147_ax();
        func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111267_a).func_111128_a(4.0D);
        func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111263_d).func_111128_a(0.25D);
    }
    /** isBreedingItem: the seeds that tempt it */
    @Override public boolean func_70877_b(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return stack != null && !stack.func_190926_b() && new SeedSet().contains(stack.func_77973_b()); }
    /** createChild */
    public legacybridge.v1122.net.minecraft.entity.passive.EntityChicken func_90011_a(legacybridge.v1122.net.minecraft.entity.EntityAgeable mate) { return new EntityChicken(field_70170_p); }
    /** TEMPTATION_ITEMS, read when asked (the Items fields are filled after this class may load) */
    private static final class SeedSet extends java.util.AbstractSet<Object> {
        private static java.util.List<Object> items() { return java.util.Arrays.asList(legacybridge.v1122.net.minecraft.init.Items.field_151014_N, legacybridge.v1122.net.minecraft.init.Items.field_151081_bc, legacybridge.v1122.net.minecraft.init.Items.field_151080_bb, legacybridge.v1122.net.minecraft.init.Items.field_185163_cU); }
        @Override public boolean contains(Object o) { return o != null && items().contains(o); }
        @Override public java.util.Iterator<Object> iterator() { return items().iterator(); }
        @Override public int size() { return 4; }
    }
    // ---- added by tools/stubgen --merge
    public float field_70889_i = 1.0F;
    public float field_70886_e;
    public float field_70883_f;
    public float field_70884_g;
    public float field_70888_h;
    public int field_70887_j;
    /** isChickenJockey. shortcut: never (no zombie-jockey spawns bridged) */
    public boolean func_152116_bZ() { return false; }
}
