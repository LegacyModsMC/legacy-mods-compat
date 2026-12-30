// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2: one handler per fluid.
package legacybridge.v1122.net.minecraftforge.fluids.capability.templates;

import legacybridge.v1122.net.minecraftforge.fluids.Fluid;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidHandlerFluidMap implements IFluidHandler {
    protected final java.util.Map<Fluid, IFluidHandler> handlers;

    public FluidHandlerFluidMap() { this(new java.util.LinkedHashMap()); }
    public FluidHandlerFluidMap(java.util.Map handlers) { this.handlers = handlers; }

    public FluidHandlerFluidMap addHandler(Fluid fluid, IFluidHandler handler) { handlers.put(fluid, handler); return this; }

    @Override public IFluidTankProperties[] getTankProperties() {
        return handlers.values().stream().flatMap(h -> java.util.Arrays.stream(h.getTankProperties())).toArray(IFluidTankProperties[]::new);
    }
    @Override public int fill(FluidStack resource, boolean doFill) {
        var h = resource == null ? null : handlers.get(resource.getFluid());
        return h == null ? 0 : h.fill(resource, doFill);
    }
    @Override public FluidStack drain(FluidStack resource, boolean doDrain) {
        var h = resource == null ? null : handlers.get(resource.getFluid());
        return h == null ? null : h.drain(resource, doDrain);
    }
    @Override public FluidStack drain(int maxDrain, boolean doDrain) {
        for (var h : handlers.values()) { var drained = h.drain(maxDrain, doDrain); if (drained != null) return drained; }
        return null;
    }
}
