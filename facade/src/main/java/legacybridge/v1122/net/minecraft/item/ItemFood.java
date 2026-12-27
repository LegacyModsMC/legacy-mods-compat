// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemFood extends legacybridge.v1122.net.minecraft.item.Item {
    // 1.12.2's food: eaten over 32 ticks, fills hunger and saturation, maybe gives an effect
    public final int field_77855_a = 32;     // itemUseDuration
    private final int field_77853_b;          // healAmount
    private final float field_77854_c;        // saturationModifier
    private final boolean field_77856_bY;     // isWolfsFavoriteMeat
    private boolean field_77852_bZ;           // alwaysEdible
    private legacybridge.v1122.net.minecraft.potion.PotionEffect field_77851_ca; // potionId (effect when eaten)
    private float field_77858_cd;             // potionEffectProbability
    public ItemFood(int heal, float saturation, boolean wolfFood) { field_77853_b = heal; field_77854_c = saturation; field_77856_bY = wolfFood; }
    public ItemFood(int heal, boolean wolfFood) { this(heal, 0.6F, wolfFood); }
    protected ItemFood() { this(0, 0F, false); }
    /** onItemUseFinish: the player eats it */
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_77654_b(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) {
        if (entity instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
            player.func_71024_bL().func_75122_a(func_150905_g(stack), func_150906_h(stack));
            func_77849_c(stack, world, player);
        }
        stack.func_190918_g(1);
        return stack;
    }
    /** onFoodEaten: its effect, by chance */
    protected void func_77849_c(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        if (!world.field_72995_K && field_77851_ca != null && world.field_73012_v.nextFloat() < field_77858_cd) player.func_70690_d(new legacybridge.v1122.net.minecraft.potion.PotionEffect(field_77851_ca));
    }
    /** getMaxItemUseDuration */
    @Override public int func_77626_a(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return 32; }
    /** getItemUseAction */
    @Override public legacybridge.v1122.net.minecraft.item.EnumAction func_77661_b(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return legacybridge.v1122.net.minecraft.item.EnumAction.EAT; }
    /** onItemRightClick: start eating if hungry (or always edible) */
    @Override public legacybridge.v1122.net.minecraft.util.ActionResult func_77659_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) {
        var stack = player.func_184586_b(hand);
        if (player.func_71043_e(field_77852_bZ)) {
            player.func_184598_c(hand);
            return new legacybridge.v1122.net.minecraft.util.ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS, stack);
        }
        return new legacybridge.v1122.net.minecraft.util.ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL, stack);
    }
    /** getHealAmount */ public int func_150905_g(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return field_77853_b; }
    /** getSaturationModifier */ public float func_150906_h(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return field_77854_c; }
    /** isWolfsFavoriteMeat */ public boolean func_77845_h() { return field_77856_bY; }
    /** setPotionEffect */ public legacybridge.v1122.net.minecraft.item.ItemFood func_185070_a(legacybridge.v1122.net.minecraft.potion.PotionEffect effect, float chance) { field_77851_ca = effect; field_77858_cd = chance; return this; }
    /** setAlwaysEdible */ public legacybridge.v1122.net.minecraft.item.ItemFood func_77848_i() { field_77852_bZ = true; return this; }
}
