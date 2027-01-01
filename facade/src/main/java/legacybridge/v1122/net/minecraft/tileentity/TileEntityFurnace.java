// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
package legacybridge.v1122.net.minecraft.tileentity;

public class TileEntityFurnace extends TileEntityLockable implements legacybridge.v1122.net.minecraft.util.ITickable, legacybridge.v1122.net.minecraft.inventory.ISidedInventory {
    /** getItemBurnTime, in Forge 1.12.2's order: the item's own hook, vanilla's furnace table, then fuel handlers. */
    public static int func_145952_a(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        if (stack == null || stack.func_190926_b()) return 0;
        int own = stack.func_77973_b().getItemBurnTime(stack);
        if (own >= 0) return own;
        int vanilla = legacybridge.facade.vanilla.VanillaContent.burnTime(stack.func_77973_b(), stack.func_77960_j());
        return vanilla > 0 ? vanilla : legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.getFuelValue(stack);
    }
    public TileEntityFurnace() {}
    /** isItemFuel */
    public static boolean func_145954_b(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return func_145952_a(p0) > 0; }
    public int field_174906_k;
}
