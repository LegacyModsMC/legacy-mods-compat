// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.fluids.capability.wrappers;

import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler;

/** Forge's bucket handler: holds exactly one bucket (1000 mB); filling or draining replaces the container stack. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidBucketWrapper implements legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandlerItem, legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider {
    private static final int BUCKET = 1000;
    public legacybridge.v1122.net.minecraft.item.ItemStack container;

    public FluidBucketWrapper(legacybridge.v1122.net.minecraft.item.ItemStack container) { this.container = container; }

    public legacybridge.v1122.net.minecraft.item.ItemStack getContainer() { return container; }

    public boolean canFillFluidType(FluidStack fluid) {
        return fluid.getFluid() == FluidRegistry.WATER || fluid.getFluid() == FluidRegistry.LAVA || fluid.getFluid().getName().equals("milk")
                || (legacybridge.v1122.net.minecraftforge.fluids.UniversalBucket.instance() != null && FluidRegistry.getBucketFluids().contains(fluid.getFluid())); // Forge's universal bucket
    }
    public FluidStack getFluid() {
        if (container.func_77973_b() instanceof legacybridge.v1122.net.minecraftforge.fluids.UniversalBucket u) return u.getFluid(container);
        String name = String.valueOf(container.func_77973_b().getRegistryName());
        legacybridge.v1122.net.minecraftforge.fluids.Fluid f = switch (name) {
            case "minecraft:water_bucket" -> FluidRegistry.WATER;
            case "minecraft:lava_bucket" -> FluidRegistry.LAVA;
            case "minecraft:milk_bucket" -> FluidRegistry.getFluid("milk");
            default -> null;
        };
        return f == null ? null : new FluidStack(f, BUCKET);
    }
    /** As Forge: the container becomes the empty bucket, or the bucket of that fluid (FluidUtil.getFilledBucket) */
    protected void setFluid(FluidStack fluid) {
        container = fluid == null ? legacybridge.v1122.net.minecraftforge.fluids.UniversalBucket.emptyBucketStack() : legacybridge.v1122.net.minecraftforge.fluids.FluidUtil.getFilledBucket(fluid);
    }

    public legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[] getTankProperties() {
        return new legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[] {new legacybridge.v1122.net.minecraftforge.fluids.capability.FluidTankProperties(getFluid(), BUCKET)};
    }

    public int fill(FluidStack resource, boolean doFill) {
        if (container.func_190916_E() != 1 || resource == null || resource.amount < BUCKET
                || "minecraft:milk_bucket".equals(String.valueOf(container.func_77973_b().getRegistryName())) || getFluid() != null || !canFillFluidType(resource)) return 0;
        if (doFill) setFluid(resource);
        return BUCKET;
    }
    public FluidStack drain(FluidStack resource, boolean doDrain) {
        if (container.func_190916_E() != 1 || resource == null || resource.amount < BUCKET) return null;
        FluidStack contained = getFluid();
        if (contained == null || !contained.isFluidEqual(resource)) return null;
        if (doDrain) setFluid((FluidStack) null);
        return contained;
    }
    public FluidStack drain(int maxDrain, boolean doDrain) {
        if (container.func_190916_E() != 1 || maxDrain < BUCKET) return null;
        FluidStack contained = getFluid();
        if (contained == null) return null;
        if (doDrain) setFluid((FluidStack) null);
        return contained;
    }

    public boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing facing) {
        return cap == CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY;
    }
    public Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing facing) {
        return cap == CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY ? cap.cast(this) : null;
    }

}
