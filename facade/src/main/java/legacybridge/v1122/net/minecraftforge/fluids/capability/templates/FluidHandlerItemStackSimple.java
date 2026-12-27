// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fluids.capability.templates;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidHandlerItemStackSimple implements legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandlerItem, legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider {
    public legacybridge.v1122.net.minecraft.item.ItemStack container;
    public int capacity;
    public legacybridge.v1122.net.minecraftforge.fluids.FluidStack getFluid() {
        var tag = container.func_77978_p();
        return tag == null || !tag.func_74764_b(FLUID_NBT_KEY) ? null : legacybridge.v1122.net.minecraftforge.fluids.FluidStack.loadFluidStackFromNBT(tag.func_74775_l(FLUID_NBT_KEY));
    }
    protected void setFluid(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) {
        if (!container.func_77942_o()) container.func_77982_d(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        container.func_77978_p().func_74782_a(FLUID_NBT_KEY, p0.writeToNBT(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()));
    }
    /** all or nothing: only a full container can be emptied */
    public legacybridge.v1122.net.minecraftforge.fluids.FluidStack drain(int p0, boolean p1) {
        if (container.func_190916_E() != 1 || p0 <= 0) return null;
        var in = getFluid();
        if (in == null || in.amount <= 0 || !canDrainFluidType(in) || Math.min(in.amount, p0) != capacity) return null;
        var out = in.copy();
        if (p1) setContainerToEmpty();
        return out;
    }
    public boolean canFillFluidType(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) { return true; }
    protected FluidHandlerItemStackSimple() {}

    public static class Consumable extends legacybridge.v1122.net.minecraftforge.fluids.capability.templates.FluidHandlerItemStackSimple {
        public Consumable(legacybridge.v1122.net.minecraft.item.ItemStack p0, int p1) { super(p0, p1); }
        /** the container is used up */
        protected void setContainerToEmpty() {
            super.setContainerToEmpty();
            container.func_190918_g(1);
        }
        protected Consumable() {}
    }
    public static final String FLUID_NBT_KEY = "Fluid";
    public FluidHandlerItemStackSimple(legacybridge.v1122.net.minecraft.item.ItemStack container, int capacity) { this.container = container; this.capacity = capacity; }
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack getContainer() { return container; }
    public boolean canDrainFluidType(legacybridge.v1122.net.minecraftforge.fluids.FluidStack fluid) { return true; }
    protected void setContainerToEmpty() { if (container.func_77942_o()) container.func_77978_p().func_82580_o(FLUID_NBT_KEY); }
    @Override public legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[] getTankProperties() { return new legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[] {new legacybridge.v1122.net.minecraftforge.fluids.capability.FluidTankProperties(getFluid(), capacity)}; }
    @Override public int fill(legacybridge.v1122.net.minecraftforge.fluids.FluidStack resource, boolean doFill) {
        if (container.func_190916_E() != 1 || resource == null || resource.amount < capacity || !canFillFluidType(resource) || getFluid() != null) return 0;
        if (doFill) { var in = resource.copy(); in.amount = capacity; setFluid(in); }
        return capacity;
    }
    @Override public legacybridge.v1122.net.minecraftforge.fluids.FluidStack drain(legacybridge.v1122.net.minecraftforge.fluids.FluidStack resource, boolean doDrain) {
        return resource == null || resource.amount <= 0 || !resource.isFluidEqual(getFluid()) ? null : drain(resource.amount, doDrain);
    }
    @Override public boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return cap == legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY; }
    @Override public Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return hasCapability(cap, side) ? this : null; }
}
