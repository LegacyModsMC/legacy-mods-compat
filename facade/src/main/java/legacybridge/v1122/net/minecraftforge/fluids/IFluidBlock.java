package legacybridge.v1122.net.minecraftforge.fluids;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;

public interface IFluidBlock {
    default Fluid getFluid() {
        Stub.hit("IFluidBlock.getFluid()Lnet/minecraftforge/fluids/Fluid;");
        return null;
    }
    default FluidStack drain(World p0, BlockPos p1, boolean p2) {
        Stub.hit("IFluidBlock.drain(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Z)Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
    /** Forge's fluid blocks: a source block can be drained */
    default boolean canDrain(World w, BlockPos pos) { return this instanceof BlockFluidClassic c && c.isSourceBlock(w, pos); }
    default float getFilledPercentage(World p0, BlockPos p1) {
        Stub.hit("IFluidBlock.getFilledPercentage(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F");
        return 0F;
    }
}
