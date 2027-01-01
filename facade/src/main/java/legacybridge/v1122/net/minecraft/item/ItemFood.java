package legacybridge.v1122.net.minecraft.item;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.potion.PotionEffect;
import legacybridge.v1122.net.minecraft.util.ActionResult;
import legacybridge.v1122.net.minecraft.world.World;

public class ItemFood extends Item {
    // 1.12.2's food: eaten over 32 ticks, fills hunger and saturation, maybe gives an effect
    public final int field_77855_a = 32;     // itemUseDuration
    private final int field_77853_b;          // healAmount
    private final float field_77854_c;        // saturationModifier
    private final boolean field_77856_bY;     // isWolfsFavoriteMeat
    private boolean field_77852_bZ;           // alwaysEdible
    private PotionEffect field_77851_ca; // potionId (effect when eaten)
    private float field_77858_cd;             // potionEffectProbability
    public ItemFood(int heal, float saturation, boolean wolfFood) { field_77853_b = heal; field_77854_c = saturation; field_77856_bY = wolfFood; }
    public ItemFood(int heal, boolean wolfFood) { this(heal, 0.6F, wolfFood); }
    protected ItemFood() { this(0, 0F, false); }
    /** onItemUseFinish: the player eats it */
    @Override public ItemStack func_77654_b(ItemStack stack, World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) {
        if (entity instanceof EntityPlayer player) {
            player.func_71024_bL().func_75122_a(func_150905_g(stack), func_150906_h(stack));
            func_77849_c(stack, world, player);
        }
        stack.func_190918_g(1);
        return stack;
    }
    /** onFoodEaten: its effect, by chance */
    protected void func_77849_c(ItemStack stack, World world, EntityPlayer player) {
        if (!world.field_72995_K && field_77851_ca != null && world.field_73012_v.nextFloat() < field_77858_cd) player.func_70690_d(new PotionEffect(field_77851_ca));
    }
    /** getMaxItemUseDuration */
    @Override public int func_77626_a(ItemStack stack) { return 32; }
    /** getItemUseAction */
    @Override public EnumAction func_77661_b(ItemStack stack) { return EnumAction.EAT; }
    /** onItemRightClick: start eating if hungry (or always edible) */
    @Override public ActionResult func_77659_a(World world, EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) {
        var stack = player.func_184586_b(hand);
        if (player.func_71043_e(field_77852_bZ)) {
            player.func_184598_c(hand);
            return new ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL, stack);
    }
    /** getHealAmount */ public int func_150905_g(ItemStack stack) { return field_77853_b; }
    /** getSaturationModifier */ public float func_150906_h(ItemStack stack) { return field_77854_c; }
    /** isWolfsFavoriteMeat */ public boolean func_77845_h() { return field_77856_bY; }
    /** setPotionEffect */ public ItemFood func_185070_a(PotionEffect effect, float chance) { field_77851_ca = effect; field_77858_cd = chance; return this; }
    /** setAlwaysEdible */ public ItemFood func_77848_i() { field_77852_bZ = true; return this; }
}
