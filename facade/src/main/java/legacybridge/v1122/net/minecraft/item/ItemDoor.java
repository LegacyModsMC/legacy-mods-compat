// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemDoor extends legacybridge.v1122.net.minecraft.item.Item {
    /** placeDoor, as 1.12.2: both halves, the hinge by the walls and doors beside it, open when powered */
    public static void func_179235_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2, legacybridge.v1122.net.minecraft.block.Block p3, boolean p4) {
        var right = p1.func_177972_a(p2.func_176746_e());
        var left = p1.func_177972_a(p2.func_176735_f());
        int l = 0, r = 0;
        for (var p : new legacybridge.v1122.net.minecraft.util.math.BlockPos[] {left, left.func_177984_a()}) if (p0.func_180495_p(p).func_177230_c().func_149721_r(p0.func_180495_p(p))) l++;
        for (var p : new legacybridge.v1122.net.minecraft.util.math.BlockPos[] {right, right.func_177984_a()}) if (p0.func_180495_p(p).func_177230_c().func_149721_r(p0.func_180495_p(p))) r++;
        boolean doorL = p0.func_180495_p(left).func_177230_c() == p3 || p0.func_180495_p(left.func_177984_a()).func_177230_c() == p3;
        boolean doorR = p0.func_180495_p(right).func_177230_c() == p3 || p0.func_180495_p(right.func_177984_a()).func_177230_c() == p3;
        if ((!doorL || doorR) && r <= l) { if (doorR && !doorL || r < l) p4 = false; } else p4 = true;
        var up = p1.func_177984_a();
        boolean power = p0.func_175640_z(p1) || p0.func_175640_z(up);
        var state = p3.func_176223_P().func_177226_a(legacybridge.v1122.net.minecraft.block.BlockDoor.field_176520_a, p2).func_177226_a(legacybridge.v1122.net.minecraft.block.BlockDoor.field_176521_M, p4 ? legacybridge.v1122.net.minecraft.block.BlockDoor.EnumHingePosition.RIGHT : legacybridge.v1122.net.minecraft.block.BlockDoor.EnumHingePosition.LEFT)
                .func_177226_a(legacybridge.v1122.net.minecraft.block.BlockDoor.field_176522_N, power).func_177226_a(legacybridge.v1122.net.minecraft.block.BlockDoor.field_176519_b, power);
        p0.func_180501_a(p1, state.func_177226_a(legacybridge.v1122.net.minecraft.block.BlockDoor.field_176523_O, legacybridge.v1122.net.minecraft.block.BlockDoor.EnumDoorHalf.LOWER), 2);
        p0.func_180501_a(up, state.func_177226_a(legacybridge.v1122.net.minecraft.block.BlockDoor.field_176523_O, legacybridge.v1122.net.minecraft.block.BlockDoor.EnumDoorHalf.UPPER), 2);
        p0.func_175685_c(p1, p3, false);
        p0.func_175685_c(up, p3, false);
    }
    protected ItemDoor() {}
    // ---- added by tools/stubgen --merge
    public ItemDoor(legacybridge.v1122.net.minecraft.block.Block p0) {
        legacybridge.facade.Stub.hit("ItemDoor.<init>(Lnet/minecraft/block/Block;)V");
    }
}
