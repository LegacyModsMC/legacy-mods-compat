// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IPlantable {
    default legacybridge.v1122.net.minecraftforge.common.EnumPlantType getPlantType(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IPlantable.getPlantType(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraftforge/common/EnumPlantType;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.block.state.IBlockState getPlant(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        return this instanceof legacybridge.v1122.net.minecraft.block.Block b ? b.func_176223_P() : null;
    }
}
