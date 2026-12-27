// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.dispenser;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BehaviorDefaultDispenseItem implements legacybridge.v1122.net.minecraft.dispenser.IBehaviorDispenseItem {
    /** Stateless in 1.12.2. */
    public BehaviorDefaultDispenseItem() {}
    /** dispense: dispenseStack (the dispenser's sound and smoke are the modern dispenser's own) */
    @Override public final legacybridge.v1122.net.minecraft.item.ItemStack func_82482_a(IBlockSource source, legacybridge.v1122.net.minecraft.item.ItemStack stack) { return func_82487_b(source, stack); }
    /** dispenseStack: one item thrown out of the front */
    protected legacybridge.v1122.net.minecraft.item.ItemStack func_82487_b(IBlockSource source, legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        func_82486_a(source.func_82618_k(), stack.func_77979_a(1), 6, legacybridge.facade.world.LegacyBlockSource.facing(source), legacybridge.v1122.net.minecraft.block.BlockDispenser.func_149939_a(source));
        return stack;
    }
    /** doDispense: an item entity flying out of the facing side, with 1.12.2's spread */
    public static void func_82486_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.item.ItemStack stack, int speed, legacybridge.v1122.net.minecraft.util.EnumFacing facing, IPosition pos) {
        double y = pos.func_82617_b() - (facing.func_96559_d() == 0 ? 0.15625 : 0.125);
        var item = new legacybridge.v1122.net.minecraft.entity.item.EntityItem(world, pos.func_82615_a(), y, pos.func_82616_c(), stack);
        var r = new java.util.Random();
        double d = r.nextDouble() * 0.1 + 0.2;
        item.field_70159_w = facing.func_82601_c() * d + r.nextGaussian() * 0.0075 * speed;
        item.field_70181_x = 0.2 + r.nextGaussian() * 0.0075 * speed;
        item.field_70179_y = facing.func_82599_e() * d + r.nextGaussian() * 0.0075 * speed;
        world.func_72838_d(item);
    }
    // ---- added by tools/stubgen --merge
    protected void func_82485_a(legacybridge.v1122.net.minecraft.dispenser.IBlockSource p0) {
        legacybridge.facade.Stub.hit("BehaviorDefaultDispenseItem.func_82485_a(Lnet/minecraft/dispenser/IBlockSource;)V");
    }
}
