// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.fluids.capability.templates;

import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler;

/** Forge's item fluid container: the fluid lives in the stack's NBT under "Fluid"; only a single item fills or drains. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidHandlerItemStack implements legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandlerItem, legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider {
    public static final String FLUID_NBT_KEY = "Fluid";
    public legacybridge.v1122.net.minecraft.item.ItemStack container;
    protected int capacity;

    public FluidHandlerItemStack(legacybridge.v1122.net.minecraft.item.ItemStack container, int capacity) { this.container = container; this.capacity = capacity; }

    public legacybridge.v1122.net.minecraft.item.ItemStack getContainer() { return container; }

    public FluidStack getFluid() {
        legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag = container.func_77978_p();
        if (tag == null || !tag.func_74764_b(FLUID_NBT_KEY)) return null;
        return FluidStack.loadFluidStackFromNBT(tag.func_74775_l(FLUID_NBT_KEY));
    }
    protected void setFluid(FluidStack fluid) {
        if (!container.func_77942_o()) container.func_77982_d(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        legacybridge.v1122.net.minecraft.nbt.NBTTagCompound fluidTag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        fluid.writeToNBT(fluidTag);
        container.func_77978_p().func_74782_a(FLUID_NBT_KEY, fluidTag);
    }

    public legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[] getTankProperties() {
        return new legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[] {new legacybridge.v1122.net.minecraftforge.fluids.capability.FluidTankProperties(getFluid(), capacity)};
    }

    public int fill(FluidStack resource, boolean doFill) {
        if (container.func_190916_E() != 1 || resource == null || resource.amount <= 0 || !canFillFluidType(resource)) return 0;
        FluidStack contained = getFluid();
        if (contained == null) {
            int amount = Math.min(capacity, resource.amount);
            if (doFill) { FluidStack filled = resource.copy(); filled.amount = amount; setFluid(filled); }
            return amount;
        }
        if (!contained.isFluidEqual(resource)) return 0;
        int amount = Math.min(capacity - contained.amount, resource.amount);
        if (doFill && amount > 0) { contained.amount += amount; setFluid(contained); }
        return amount;
    }

    public FluidStack drain(FluidStack resource, boolean doDrain) {
        if (container.func_190916_E() != 1 || resource == null || resource.amount <= 0 || !resource.isFluidEqual(getFluid())) return null;
        return drain(resource.amount, doDrain);
    }

    public FluidStack drain(int maxDrain, boolean doDrain) {
        if (container.func_190916_E() != 1 || maxDrain <= 0) return null;
        FluidStack contained = getFluid();
        if (contained == null || contained.amount <= 0 || !canDrainFluidType(contained)) return null;
        int amount = Math.min(contained.amount, maxDrain);
        FluidStack drained = contained.copy();
        drained.amount = amount;
        if (doDrain) {
            contained.amount -= amount;
            if (contained.amount == 0) setContainerToEmpty(); else setFluid(contained);
        }
        return drained;
    }

    public boolean canFillFluidType(FluidStack fluid) { return true; }
    public boolean canDrainFluidType(FluidStack fluid) { return true; }
    protected void setContainerToEmpty() { container.func_77978_p().func_82580_o(FLUID_NBT_KEY); }

    public boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing facing) {
        return cap == CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY;
    }
    public Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing facing) {
        return cap == CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY ? cap.cast(this) : null;
    }
}
