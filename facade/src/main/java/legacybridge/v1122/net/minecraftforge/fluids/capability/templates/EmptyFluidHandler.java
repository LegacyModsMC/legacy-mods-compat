// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics: a handler that holds nothing.
package legacybridge.v1122.net.minecraftforge.fluids.capability.templates;

import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EmptyFluidHandler implements legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler, legacybridge.v1122.net.minecraftforge.fluids.IFluidTank {
    public static final IFluidTankProperties[] EMPTY_TANK_PROPERTIES_ARRAY = new IFluidTankProperties[0];
    public static final EmptyFluidHandler INSTANCE = new EmptyFluidHandler();
    protected EmptyFluidHandler() {}
    @Override public IFluidTankProperties[] getTankProperties() { return EMPTY_TANK_PROPERTIES_ARRAY; }
    @Override public int fill(FluidStack resource, boolean doFill) { return 0; }
    @Override public FluidStack drain(FluidStack resource, boolean doDrain) { return null; }
    @Override public FluidStack drain(int maxDrain, boolean doDrain) { return null; }
    @Override public FluidStack getFluid() { return null; }
    @Override public int getFluidAmount() { return 0; }
    @Override public int getCapacity() { return 0; }
}
