package legacybridge.v1122.net.minecraft.block;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;

public interface IGrowable {
    default boolean func_176473_a(World p0, BlockPos p1, IBlockState p2, boolean p3) {
        Stub.hit("IGrowable.func_176473_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Z)Z");
        return false;
    }
    default boolean func_180670_a(World p0, java.util.Random p1, BlockPos p2, IBlockState p3) {
        Stub.hit("IGrowable.func_180670_a(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Z");
        return false;
    }
    default void func_176474_b(World p0, java.util.Random p1, BlockPos p2, IBlockState p3) {
        Stub.hit("IGrowable.func_176474_b(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V");
    }
}
