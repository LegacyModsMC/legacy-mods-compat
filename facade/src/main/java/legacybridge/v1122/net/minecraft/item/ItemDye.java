// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemDye extends legacybridge.v1122.net.minecraft.item.Item {
    /** dyeColors: black (0) to white (15), 1.12.2's values. */
    public static int[] field_150922_c = {1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 11250603, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320};
    public ItemDye() {}
    /** getSubItems: the 16 dyes */
    @Override public void func_150895_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs tab, legacybridge.v1122.net.minecraft.util.NonNullList items) { if (func_194125_a(tab)) for (int m = 0; m < 16; m++) items.add(new legacybridge.v1122.net.minecraft.item.ItemStack(this, 1, m)); }
    /** a mod's own plant grows by its rules, any other the modern way; one bone meal is used up */
    public static boolean applyBonemeal(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p3, legacybridge.v1122.net.minecraft.util.EnumHand p4) {
        var state = p1.func_180495_p(p2);
        var id = state.func_177230_c().getRegistryName();
        // vanilla's own crops and saplings are the modern game's to grow: their legacy stand-ins have no growing code
        if (!(state.func_177230_c() instanceof legacybridge.v1122.net.minecraft.block.IGrowable g) || id != null && id.func_110624_b().equals("minecraft")) {
            if (!(p1 instanceof legacybridge.facade.world.BridgedWorld w) || w.access() == null || !w.access().bonemeal(p2.func_177958_n(), p2.func_177956_o(), p2.func_177952_p())) return false;
            if (!p1.field_72995_K) p0.func_190918_g(1);
            return true;
        }
        if (!g.func_176473_a(p1, p2, state, p1.field_72995_K)) return false;
        if (!p1.field_72995_K) {
            if (g.func_180670_a(p1, p1.field_73012_v, p2, state)) g.func_176474_b(p1, p1.field_73012_v, p2, state);
            p0.func_190918_g(1);
        }
        return true;
    }
    // ---- added by tools/stubgen --merge
    public static void func_180617_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, int p2) {
        legacybridge.facade.Stub.hit("ItemDye.func_180617_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;I)V");
    }
    // ---- added by tools/stubgen --merge
    /** applyBonemeal without a player (dispensers, machines) */
    public static boolean func_179234_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return applyBonemeal(stack, world, pos, null, null); }
}
