// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidStack {
    public int amount;
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag;
    private Fluid fluid;
    /** As Forge: a null or unregistered fluid is an error. */
    public FluidStack(Fluid fluid, int amount) {
        if (fluid == null) throw new IllegalArgumentException("Cannot create a fluidstack from a null fluid");
        if (!FluidRegistry.isFluidRegistered(fluid))
            throw new IllegalArgumentException("Cannot create a fluidstack from an unregistered fluid " + fluid.getName() + " (type " + fluid.getClass().getName() + ")");
        this.fluid = fluid;
        this.amount = amount;
    }
    public FluidStack(Fluid fluid, int amount, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        this(fluid, amount);
        if (nbt != null) tag = nbt.func_74737_b();
    }
    public FluidStack(FluidStack stack, int amount) { this(stack.getFluid(), amount, stack.tag); }
    /** Null for a missing or unknown fluid, as Forge. */
    public static FluidStack loadFluidStackFromNBT(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        if (nbt == null || !nbt.func_150297_b("FluidName", 8)) return null;
        Fluid fluid = FluidRegistry.getFluid(nbt.func_74779_i("FluidName"));
        if (fluid == null) return null;
        FluidStack stack = new FluidStack(fluid, nbt.func_74762_e("Amount"));
        if (nbt.func_74764_b("Tag")) stack.tag = nbt.func_74775_l("Tag");
        return stack;
    }
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound writeToNBT(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        nbt.func_74778_a("FluidName", FluidRegistry.getFluidName(fluid));
        nbt.func_74768_a("Amount", amount);
        if (tag != null) nbt.func_74782_a("Tag", tag);
        return nbt;
    }
    public final Fluid getFluid() { return fluid; }
    public String getLocalizedName() { return fluid.getLocalizedName(this); }
    public String getUnlocalizedName() { return fluid.getUnlocalizedName(); }
    public FluidStack copy() { return new FluidStack(fluid, amount, tag); }
    public boolean isFluidEqual(FluidStack other) {
        return other != null && fluid == other.fluid && (tag == null ? other.tag == null : tag.equals(other.tag));
    }
    public boolean isFluidStackIdentical(FluidStack other) { return isFluidEqual(other) && amount == other.amount; }
    protected FluidStack() {}
    // ---- added by tools/stubgen --merge
    /** Forge: same fluid and at least as much */
    public boolean containsFluid(FluidStack p0) { return isFluidEqual(p0) && amount >= p0.amount; }
}
