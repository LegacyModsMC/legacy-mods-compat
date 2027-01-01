// Started as a GENERATED STUB (tools/stubgen); constructor hand-implemented. Other members are stubs.
package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.properties.PropertyBool;
import legacybridge.v1122.net.minecraft.block.properties.PropertyEnum;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.util.EnumFacing;

public class BlockDoor extends Block {
    public static final PropertyBool field_176522_N = PropertyBool.func_177716_a("powered");
    public static final PropertyEnum field_176523_O = PropertyEnum.func_177709_a("half", BlockDoor.EnumDoorHalf.class);
    /** The door's five properties and 1.12.2's default state; its behaviour (opening, the two halves together) is not implemented yet. */
    protected BlockDoor(legacybridge.v1122.net.minecraft.block.material.Material p0) {
        super(p0);
        func_180632_j(field_176227_L.func_177621_b().func_177226_a(field_176520_a, EnumFacing.NORTH).func_177226_a(field_176519_b, false)
                .func_177226_a(field_176521_M, EnumHingePosition.LEFT).func_177226_a(field_176522_N, false).func_177226_a(field_176523_O, EnumDoorHalf.LOWER));
    }
    @Override protected legacybridge.v1122.net.minecraft.block.state.BlockStateContainer func_180661_e() {
        return new legacybridge.v1122.net.minecraft.block.state.BlockStateContainer(this, new legacybridge.v1122.net.minecraft.block.properties.IProperty[] {field_176523_O, field_176520_a, field_176519_b, field_176521_M, field_176522_N});
    }
    /** getStateFromMeta, as 1.12.2: upper half = 8 | hinge right 1 | powered 2; lower half = facing | open 4 */
    @Override public IBlockState func_176203_a(int meta) {
        var s = func_176223_P();
        return (meta & 8) > 0
                ? s.func_177226_a(field_176523_O, EnumDoorHalf.UPPER).func_177226_a(field_176521_M, (meta & 1) > 0 ? EnumHingePosition.RIGHT : EnumHingePosition.LEFT).func_177226_a(field_176522_N, (meta & 2) > 0)
                : s.func_177226_a(field_176523_O, EnumDoorHalf.LOWER).func_177226_a(field_176520_a, EnumFacing.func_176731_b(meta & 3).func_176735_f()).func_177226_a(field_176519_b, (meta & 4) > 0);
    }
    /** getMetaFromState */
    @Override public int func_176201_c(IBlockState s) {
        if (s.func_177229_b(field_176523_O) == EnumDoorHalf.UPPER)
            return 8 | (s.func_177229_b(field_176521_M) == EnumHingePosition.RIGHT ? 1 : 0) | ((Boolean) s.func_177229_b(field_176522_N) ? 2 : 0);
        return ((EnumFacing) s.func_177229_b(field_176520_a)).func_176746_e().func_176736_b() | ((Boolean) s.func_177229_b(field_176519_b) ? 4 : 0);
    }
    /** isPassable: open, which the lower half knows */
    @Override public boolean func_176205_b(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        var s = world.func_180495_p(pos);
        if (s.func_177229_b(field_176523_O) == EnumDoorHalf.UPPER) s = world.func_180495_p(pos.func_177977_b());
        return s.func_177230_c() == this && (Boolean) s.func_177229_b(field_176519_b);
    }
    /** getItemDropped, as 1.12.2: the lower half drops the door item of the block's name (wooden_door, iron_door, ...), the upper half nothing */
    public legacybridge.v1122.net.minecraft.item.Item func_180660_a(IBlockState state, java.util.Random rand, int fortune) {
        var air = legacybridge.v1122.net.minecraft.init.Items.field_190931_a;
        if (state != null && state.func_177229_b(field_176523_O) == EnumDoorHalf.UPPER) return air;
        var rl = getRegistryName();
        var item = rl == null ? null : legacybridge.v1122.net.minecraft.item.Item.func_111206_d(rl.toString());
        return item == null ? air : item;
    }
    protected BlockDoor() {}

    public enum EnumDoorHalf implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        UPPER, LOWER;

        /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */

        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }

        public String toString() { return func_176610_l(); }
    }
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176520_a = BlockHorizontal.field_185512_D; // vanilla 1.12.2
    public static PropertyEnum field_176521_M = PropertyEnum.func_177709_a("hinge", BlockDoor.EnumHingePosition.class); // vanilla 1.12.2
    public enum EnumHingePosition implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        LEFT, RIGHT;
        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }
        @Override public String toString() { return func_176610_l(); }
    }
    public static PropertyBool field_176519_b = PropertyBool.func_177716_a("open");
    /** isFullCube */
    public boolean func_149686_d(IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(IBlockState p0) { return false; }
}
