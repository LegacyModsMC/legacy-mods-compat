package legacybridge.v1122.net.minecraft.dispenser;

import legacybridge.facade.Stub;

public interface IBlockSource extends ILocatableSource {
    default legacybridge.v1122.net.minecraft.util.math.BlockPos func_180699_d() {
        Stub.hit("IBlockSource.func_180699_d()Lnet/minecraft/util/math/BlockPos;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.block.state.IBlockState func_189992_e() {
        Stub.hit("IBlockSource.func_189992_e()Lnet/minecraft/block/state/IBlockState;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.tileentity.TileEntity func_150835_j() {
        Stub.hit("IBlockSource.func_150835_j()Lnet/minecraft/tileentity/TileEntity;");
        return null;
    }
}
