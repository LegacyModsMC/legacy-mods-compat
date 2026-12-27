// Started as a GENERATED STUB by tools/stubgen; implemented as Forge 1.12.2's FluidTank.
package legacybridge.v1122.net.minecraftforge.fluids;

/** A fluid tank, as Forge 1.12.2: fill and drain (respecting canFill/canDrain), capacity, NBT ("Empty" when empty). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidTank implements IFluidTank, legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler {
    public FluidStack fluid;
    public int capacity;
    public legacybridge.v1122.net.minecraft.tileentity.TileEntity tile;
    protected boolean canFill = true, canDrain = true;

    public FluidTank(int capacity) { this(null, capacity); }
    public FluidTank(FluidStack fluid, int capacity) { this.fluid = fluid; this.capacity = capacity; }
    public FluidTank(Fluid fluid, int amount, int capacity) { this(new FluidStack(fluid, amount), capacity); }
    protected FluidTank() {}

    public FluidTank readFromNBT(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        fluid = nbt.func_74764_b("Empty") ? null : FluidStack.loadFluidStackFromNBT(nbt);
        return this;
    }

    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound writeToNBT(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        if (fluid != null) fluid.writeToNBT(nbt);
        else nbt.func_74778_a("Empty", "");
        return nbt;
    }

    public FluidStack getFluid() { return fluid; }
    public void setFluid(FluidStack fluid) { this.fluid = fluid; }
    public int getFluidAmount() { return fluid == null ? 0 : fluid.amount; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setTileEntity(legacybridge.v1122.net.minecraft.tileentity.TileEntity tile) { this.tile = tile; }

    public legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[] getTankProperties() {
        FluidTank tank = this;
        return new legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[]{new legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties() {
            public FluidStack getContents() { return tank.fluid == null ? null : tank.fluid.copy(); }
            public int getCapacity() { return tank.capacity; }
            public boolean canFill() { return tank.canFill(); }
            public boolean canDrain() { return tank.canDrain(); }
            public boolean canFillFluidType(FluidStack f) { return tank.canFillFluidType(f); }
            public boolean canDrainFluidType(FluidStack f) { return tank.canDrainFluidType(f); }
        }};
    }

    public int fill(FluidStack resource, boolean doFill) { return canFillFluidType(resource) ? fillInternal(resource, doFill) : 0; }

    /** fillInternal: as much as fits, ignoring canFill. */
    public int fillInternal(FluidStack resource, boolean doFill) {
        if (resource == null || resource.amount <= 0) return 0;
        if (!doFill) {
            if (fluid == null) return Math.min(capacity, resource.amount);
            if (!fluid.isFluidEqual(resource)) return 0;
            return Math.min(capacity - fluid.amount, resource.amount);
        }
        if (fluid == null) {
            fluid = new FluidStack(resource, Math.min(capacity, resource.amount));
            onContentsChanged();
            return fluid.amount;
        }
        if (!fluid.isFluidEqual(resource)) return 0;
        int filled = Math.min(capacity - fluid.amount, resource.amount);
        fluid.amount += filled;
        if (filled > 0) onContentsChanged();
        return filled;
    }

    public FluidStack drain(FluidStack resource, boolean doDrain) { return canDrainFluidType(getFluid()) ? drainInternal(resource, doDrain) : null; }
    public FluidStack drain(int maxDrain, boolean doDrain) { return canDrainFluidType(fluid) ? drainInternal(maxDrain, doDrain) : null; }

    public FluidStack drainInternal(FluidStack resource, boolean doDrain) {
        if (resource == null || !resource.isFluidEqual(getFluid())) return null;
        return drainInternal(resource.amount, doDrain);
    }

    public FluidStack drainInternal(int maxDrain, boolean doDrain) {
        if (fluid == null || maxDrain <= 0) return null;
        int drained = Math.min(maxDrain, fluid.amount);
        FluidStack out = new FluidStack(fluid, drained);
        if (doDrain) {
            fluid.amount -= drained;
            if (fluid.amount <= 0) fluid = null;
            onContentsChanged();
        }
        return out;
    }

    public boolean canFill() { return canFill; }
    public boolean canDrain() { return canDrain; }
    public void setCanFill(boolean canFill) { this.canFill = canFill; }
    public void setCanDrain(boolean canDrain) { this.canDrain = canDrain; }
    public boolean canFillFluidType(FluidStack fluid) { return canFill(); }
    public boolean canDrainFluidType(FluidStack fluid) { return fluid != null && canDrain(); }
    protected void onContentsChanged() {}
}
