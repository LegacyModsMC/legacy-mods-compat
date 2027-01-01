package legacybridge.v1122.net.minecraftforge.common;

public interface IPlantable {
    default legacybridge.v1122.net.minecraft.block.state.IBlockState getPlant(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        return this instanceof legacybridge.v1122.net.minecraft.block.Block b ? b.func_176223_P() : null;
    }
}
