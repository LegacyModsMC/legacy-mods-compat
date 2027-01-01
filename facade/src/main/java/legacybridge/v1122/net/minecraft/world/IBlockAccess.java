package legacybridge.v1122.net.minecraft.world;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

public interface IBlockAccess {
    default legacybridge.v1122.net.minecraft.tileentity.TileEntity func_175625_s(BlockPos p0) {
        Stub.hit("IBlockAccess.func_175625_s(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/tileentity/TileEntity;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.block.state.IBlockState func_180495_p(BlockPos p0) {
        Stub.hit("IBlockAccess.func_180495_p(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;");
        return null;
    }
    default int func_175626_b(BlockPos p0, int p1) {
        Stub.hit("IBlockAccess.func_175626_b(Lnet/minecraft/util/math/BlockPos;I)I");
        return 0;
    }
    default boolean func_175623_d(BlockPos p0) {
        Stub.hit("IBlockAccess.func_175623_d(Lnet/minecraft/util/math/BlockPos;)Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.world.biome.Biome func_180494_b(BlockPos p0) {
        Stub.hit("IBlockAccess.func_180494_b(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/world/biome/Biome;");
        return null;
    }
    default int func_175627_a(BlockPos p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1) {
        Stub.hit("IBlockAccess.func_175627_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)I");
        return 0;
    }
    default WorldType func_175624_G() {
        Stub.hit("IBlockAccess.func_175624_G()Lnet/minecraft/world/WorldType;");
        return null;
    }
    default boolean isSideSolid(BlockPos p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1, boolean p2) {
        Stub.hit("IBlockAccess.isSideSolid(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;Z)Z");
        return false;
    }
}
