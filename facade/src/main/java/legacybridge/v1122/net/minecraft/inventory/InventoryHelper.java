package legacybridge.v1122.net.minecraft.inventory;

public class InventoryHelper {
    public static void func_180175_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, IInventory p2) {
        // dropInventoryItems: every stack at the block's centre (Thaumcraft's pedestals and tables drop their contents this way in breakBlock)
        for (int i = 0; i < p2.func_70302_i_(); i++) {
            func_180173_a(p0, p1.func_177958_n() + 0.5, p1.func_177956_o() + 0.5, p1.func_177952_p() + 0.5, p2.func_70301_a(i));
        }
    }
    protected InventoryHelper() {}
    /** spawnItemStack. shortcut: one entity with the whole stack and no random scatter (vanilla splits it in pieces) */
    public static void func_180173_a(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z, legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        if (stack.func_190926_b()) return;
        var e = new legacybridge.v1122.net.minecraft.entity.item.EntityItem(world, x, y, z, stack.func_77946_l());
        world.func_72838_d(e);
    }
}
