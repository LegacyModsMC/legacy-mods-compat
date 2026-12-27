// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IFluidBlock {
    default legacybridge.v1122.net.minecraftforge.fluids.Fluid getFluid() {
        legacybridge.facade.Stub.hit("IFluidBlock.getFluid()Lnet/minecraftforge/fluids/Fluid;");
        return null;
    }
    default legacybridge.v1122.net.minecraftforge.fluids.FluidStack drain(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, boolean p2) {
        legacybridge.facade.Stub.hit("IFluidBlock.drain(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Z)Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
    /** Forge's fluid blocks: a source block can be drained */
    default boolean canDrain(legacybridge.v1122.net.minecraft.world.World w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return this instanceof BlockFluidClassic c && c.isSourceBlock(w, pos); }
    default float getFilledPercentage(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IFluidBlock.getFilledPercentage(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F");
        return 0F;
    }
}
