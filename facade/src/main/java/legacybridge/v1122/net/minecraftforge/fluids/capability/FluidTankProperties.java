// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.fluids.capability;

import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;

/** Forge's fixed tank description: a copy of the contents, the capacity, and whether it can fill or drain at all. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidTankProperties implements IFluidTankProperties {
    private final FluidStack contents;
    private final int capacity;
    private final boolean canFill, canDrain;

    public FluidTankProperties(FluidStack contents, int capacity, boolean canFill, boolean canDrain) {
        this.contents = contents == null ? null : contents.copy();
        this.capacity = capacity;
        this.canFill = canFill;
        this.canDrain = canDrain;
    }
    public FluidTankProperties(FluidStack contents, int capacity) { this(contents, capacity, true, true); }
    protected FluidTankProperties() { this(null, 0, false, false); }

    public FluidStack getContents() { return contents == null ? null : contents.copy(); }
    public int getCapacity() { return capacity; }
    public boolean canFill() { return canFill; }
    public boolean canDrain() { return canDrain; }
    public boolean canFillFluidType(FluidStack fluid) { return canFill; }
    public boolean canDrainFluidType(FluidStack fluid) { return canDrain; }
}
