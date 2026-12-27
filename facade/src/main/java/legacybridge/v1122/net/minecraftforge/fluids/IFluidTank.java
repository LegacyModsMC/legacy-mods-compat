// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IFluidTank {
    default legacybridge.v1122.net.minecraftforge.fluids.FluidStack getFluid() {
        legacybridge.facade.Stub.hit("IFluidTank.getFluid()Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
    default int getFluidAmount() {
        legacybridge.facade.Stub.hit("IFluidTank.getFluidAmount()I");
        return 0;
    }
    default int getCapacity() {
        legacybridge.facade.Stub.hit("IFluidTank.getCapacity()I");
        return 0;
    }
    default legacybridge.v1122.net.minecraftforge.fluids.FluidTankInfo getInfo() {
        return new FluidTankInfo(this); // as every Forge tank does; null stopped Thaumcraft's spa for good
    }
    default int fill(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0, boolean p1) {
        legacybridge.facade.Stub.hit("IFluidTank.fill(Lnet/minecraftforge/fluids/FluidStack;Z)I");
        return 0;
    }
    default legacybridge.v1122.net.minecraftforge.fluids.FluidStack drain(int p0, boolean p1) {
        legacybridge.facade.Stub.hit("IFluidTank.drain(IZ)Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
}
