// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2: several handlers as one, asked in order.
package legacybridge.v1122.net.minecraftforge.fluids.capability.templates;

import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidHandlerConcatenate implements IFluidHandler {
    protected final IFluidHandler[] subHandlers;

    public FluidHandlerConcatenate(IFluidHandler... subHandlers) { this.subHandlers = subHandlers; }
    public FluidHandlerConcatenate(java.util.Collection subHandlers) { this.subHandlers = (IFluidHandler[]) subHandlers.toArray(new IFluidHandler[0]); }

    @Override public IFluidTankProperties[] getTankProperties() {
        return java.util.Arrays.stream(subHandlers).flatMap(h -> java.util.Arrays.stream(h.getTankProperties())).toArray(IFluidTankProperties[]::new);
    }

    @Override public int fill(FluidStack resource, boolean doFill) {
        if (resource == null || resource.amount <= 0) return 0;
        resource = resource.copy();
        int total = 0;
        for (var h : subHandlers) {
            int filled = h.fill(resource, doFill);
            total += filled;
            resource.amount -= filled;
            if (resource.amount <= 0) break;
        }
        return total;
    }

    @Override public FluidStack drain(FluidStack resource, boolean doDrain) {
        if (resource == null || resource.amount <= 0) return null;
        resource = resource.copy();
        FluidStack total = null;
        for (var h : subHandlers) {
            var drained = h.drain(resource, doDrain);
            if (drained == null) continue;
            if (total == null) total = drained; else total.amount += drained.amount;
            resource.amount -= drained.amount;
            if (resource.amount <= 0) break;
        }
        return total;
    }

    @Override public FluidStack drain(int maxDrain, boolean doDrain) {
        if (maxDrain == 0) return null;
        FluidStack total = null;
        for (var h : subHandlers) {
            var drained = total == null ? h.drain(maxDrain, doDrain) : h.drain(new FluidStack(total, maxDrain), doDrain);
            if (drained == null) continue;
            if (total == null) total = drained; else total.amount += drained.amount;
            maxDrain -= drained.amount;
            if (maxDrain <= 0) break;
        }
        return total;
    }
}
