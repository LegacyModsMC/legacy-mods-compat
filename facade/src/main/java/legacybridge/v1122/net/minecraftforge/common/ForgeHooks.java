// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ForgeHooks {
    /** the tool's level for the block's tool class is high enough */
    public static boolean canToolHarvestBlock(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.item.ItemStack p2) {
        var state = p0.func_180495_p(p1);
        String tool = state.func_177230_c().getHarvestTool(state);
        return !p2.func_190926_b() && tool != null && p2.func_77973_b().getHarvestLevel(p2, tool, null, null) >= state.func_177230_c().getHarvestLevel(state);
    }
    /** onBlockBreakEvent, for a block legacy code is about to break for a player (a hammer's other eight): -1 if some mod, old or new, forbids it, else the experience it holds. */
    public static int onBlockBreakEvent(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.world.GameType gameType, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return world instanceof legacybridge.facade.world.BridgedWorld w ? w.legacyBridgeBreakEvent(player, pos) : 0; }
    /** defaultRecipeGetRemainingItems: each slot's container item (Forge 1.12.2) */
    public static legacybridge.v1122.net.minecraft.util.NonNullList defaultRecipeGetRemainingItems(legacybridge.v1122.net.minecraft.inventory.InventoryCrafting inv) {
        legacybridge.v1122.net.minecraft.util.NonNullList ret = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(inv.func_70302_i_(), legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
        for (int i = 0; i < ret.size(); i++) ret.set(i, getContainerItem(inv.func_70301_a(i)));
        return ret;
    }
    /** getContainerItem: what's left in the grid (a tool that took damage), or EMPTY once it breaks (Forge 1.12.2) */
    public static legacybridge.v1122.net.minecraft.item.ItemStack getContainerItem(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        if (stack.func_190926_b() || !stack.func_77973_b().hasContainerItem(stack)) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        legacybridge.v1122.net.minecraft.item.ItemStack c = stack.func_77973_b().getContainerItem(stack);
        if (c != null && !c.func_190926_b() && c.func_77984_f() && c.func_77960_j() > c.func_77958_k()) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        return c == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : c;
    }
    private static final ThreadLocal<legacybridge.v1122.net.minecraft.entity.player.EntityPlayer> CRAFTING_PLAYER = new ThreadLocal<>();
    public static legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getCraftingPlayer() { return CRAFTING_PLAYER.get(); }
    public static void setCraftingPlayer(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) {
        CRAFTING_PLAYER.set(p0);
    }
    protected ForgeHooks() {}
    private static final java.util.Set<String> LEGACY_BRIDGE_FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    /** Legacy Mods Compat: posts the event; one mod's failing handler is logged once and stops nobody else. True if it was cancelled. */
    public static boolean legacyBridgePost(legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event event) {
        return MinecraftForge.EVENT_BUS.post(event, (mod, ex) -> {
            if (LEGACY_BRIDGE_FAILED.add(mod + event.getClass().getName() + ex.getClass().getName()))
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy {} handler of {} failed (logged once)", event.getClass().getSimpleName(), mod, ex);
        });
    }
    /** getLootingLevel: the killer's looting enchantment, then what handlers make of it. */
    public static int legacyBridgeLooting(legacybridge.v1122.net.minecraft.entity.EntityLivingBase target, legacybridge.v1122.net.minecraft.util.DamageSource source) {
        var looting = legacybridge.v1122.net.minecraft.enchantment.Enchantment.func_180305_b("looting");
        var killer = source == null ? null : source.func_76346_g();
        int level = killer instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase k && looting != null
                ? legacybridge.v1122.net.minecraft.enchantment.EnchantmentHelper.func_185284_a(looting, k) : 0;
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.living.LootingLevelEvent(target, source, level);
        legacyBridgePost(event);
        return event.getLootingLevel();
    }
    /** the item's own use. shortcut: no block snapshots, so PlaceEvent handlers can't veto it */
    public static legacybridge.v1122.net.minecraft.util.EnumActionResult onPlaceItemIntoWorld(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, legacybridge.v1122.net.minecraft.world.World p2, legacybridge.v1122.net.minecraft.util.math.BlockPos p3, legacybridge.v1122.net.minecraft.util.EnumFacing p4, float p5, float p6, float p7, legacybridge.v1122.net.minecraft.util.EnumHand p8) { return p0.func_179546_a(p1, p2, p3, p8, p4, p5, p6, p7); }
    // ---- added by tools/stubgen --merge
    public static boolean canHarvestBlock(legacybridge.v1122.net.minecraft.block.Block p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, legacybridge.v1122.net.minecraft.world.IBlockAccess p2, legacybridge.v1122.net.minecraft.util.math.BlockPos p3) {
        return p0.canHarvestBlock(p2, p3, p1); // the block's own rule (Block.canHarvestBlock)
    }
    public static float blockStrength(legacybridge.v1122.net.minecraft.block.state.IBlockState p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, legacybridge.v1122.net.minecraft.world.World p2, legacybridge.v1122.net.minecraft.util.math.BlockPos p3) {
        // the share of the block one tick of digging breaks, as Forge 1.12.2
        float hardness = p0.func_185887_b(p2, p3);
        if (hardness < 0.0F) return 0.0F;
        return p1.getDigSpeed(p0, p3) / hardness / (canHarvestBlock(p0.func_177230_c(), p1, p2, p3) ? 30F : 100F);
    }
    /** one of the tool's classes is the block's */
    public static boolean isToolEffective(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.item.ItemStack p2) {
        var state = p0.func_180495_p(p1);
        for (Object type : p2.func_77973_b().getToolClasses(p2)) if (state.func_177230_c().isToolEffective((String) type, state)) return true;
        return false;
    }
    public static void onLivingJump(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0) {
        legacybridge.facade.Stub.hit("ForgeHooks.onLivingJump(Lnet/minecraft/entity/EntityLivingBase;)V");
    }
    // ---- added by tools/stubgen --merge
    /** onTravelToDimension. shortcut: no EntityTravelToDimensionEvent is posted (no mod here cancels one); always allowed. */
    public static boolean onTravelToDimension(legacybridge.v1122.net.minecraft.entity.Entity p0, int p1) { return true; }
    // ---- added by tools/stubgen --merge
    /** onPlayerTossEvent: the player throws the item. The bridge posts ItemTossEvent for throws in the game itself; here for a mod's own. */
    public static legacybridge.v1122.net.minecraft.entity.item.EntityItem onPlayerTossEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.item.ItemStack item, boolean includeName) {
        return player.func_146097_a(item, false, includeName);
    }
    // ---- added by tools/stubgen --merge
    public static float getEnchantPower(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) { return p0.func_180495_p(p1).func_177230_c().getEnchantPowerBonus(p0, p1); }
    public static legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock onRightClickBlock(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.util.EnumHand p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.util.EnumFacing p3, legacybridge.v1122.net.minecraft.util.math.Vec3d p4) { var e = new legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p0, p1, p2, p3, p4); legacyBridgePost(e); return e; }
}
