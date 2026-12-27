package legacybridge.v1122.net.minecraftforge.fluids.capability.wrappers;

import legacybridge.v1122.net.minecraft.block.BlockLiquid;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraftforge.fluids.Fluid;
import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.capability.FluidTankProperties;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties;

/** Forge 1.12.2's wrapper of a vanilla water or lava block: a source block drains as one bucket and leaves air. */
// shortcut: filling (placing liquid) gives 0, as no target mod pours through it; port Forge's fill when one does
public class BlockLiquidWrapper implements IFluidHandler {
    protected final BlockLiquid blockLiquid;
    protected final World world;
    protected final BlockPos blockPos;

    public BlockLiquidWrapper(BlockLiquid blockLiquid, World world, BlockPos blockPos) {
        this.blockLiquid = blockLiquid; this.world = world; this.blockPos = blockPos;
    }

    private Fluid fluid() {
        return blockLiquid.func_176223_P().func_185904_a() == legacybridge.v1122.net.minecraft.block.material.Material.field_151587_i ? FluidRegistry.LAVA : FluidRegistry.WATER;
    }

    private boolean isSource() {
        var state = world.func_180495_p(blockPos);
        return state.func_177230_c() == blockLiquid && (Integer) state.func_177229_b(BlockLiquid.field_176367_b) == 0;
    }

    @Override public IFluidTankProperties[] getTankProperties() {
        return new IFluidTankProperties[] {new FluidTankProperties(isSource() ? new FluidStack(fluid(), Fluid.BUCKET_VOLUME) : null, Fluid.BUCKET_VOLUME, false, true)};
    }

    @Override public int fill(FluidStack resource, boolean doFill) { return 0; }

    @Override public FluidStack drain(FluidStack resource, boolean doDrain) {
        return resource == null || resource.getFluid() != fluid() ? null : drain(resource.amount, doDrain);
    }

    @Override public FluidStack drain(int maxDrain, boolean doDrain) {
        if (maxDrain < Fluid.BUCKET_VOLUME || !isSource()) return null;
        if (doDrain) world.func_175656_a(blockPos, legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P());
        return new FluidStack(fluid(), Fluid.BUCKET_VOLUME);
    }
}
