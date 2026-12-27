// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fluids.capability;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IFluidHandler {
    default legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[] getTankProperties() {
        legacybridge.facade.Stub.hit("IFluidHandler.getTankProperties()[Lnet/minecraftforge/fluids/capability/IFluidTankProperties;");
        return null;
    }
    default int fill(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0, boolean p1) {
        legacybridge.facade.Stub.hit("IFluidHandler.fill(Lnet/minecraftforge/fluids/FluidStack;Z)I");
        return 0;
    }
    default legacybridge.v1122.net.minecraftforge.fluids.FluidStack drain(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0, boolean p1) {
        legacybridge.facade.Stub.hit("IFluidHandler.drain(Lnet/minecraftforge/fluids/FluidStack;Z)Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
    default legacybridge.v1122.net.minecraftforge.fluids.FluidStack drain(int p0, boolean p1) {
        legacybridge.facade.Stub.hit("IFluidHandler.drain(IZ)Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
}
