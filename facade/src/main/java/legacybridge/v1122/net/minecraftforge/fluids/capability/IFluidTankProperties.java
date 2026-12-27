// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fluids.capability;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IFluidTankProperties {
    default legacybridge.v1122.net.minecraftforge.fluids.FluidStack getContents() {
        legacybridge.facade.Stub.hit("IFluidTankProperties.getContents()Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
    default int getCapacity() {
        legacybridge.facade.Stub.hit("IFluidTankProperties.getCapacity()I");
        return 0;
    }
    default boolean canFill() {
        legacybridge.facade.Stub.hit("IFluidTankProperties.canFill()Z");
        return false;
    }
    default boolean canDrain() {
        legacybridge.facade.Stub.hit("IFluidTankProperties.canDrain()Z");
        return false;
    }
    default boolean canFillFluidType(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) {
        legacybridge.facade.Stub.hit("IFluidTankProperties.canFillFluidType(Lnet/minecraftforge/fluids/FluidStack;)Z");
        return false;
    }
    default boolean canDrainFluidType(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) {
        legacybridge.facade.Stub.hit("IFluidTankProperties.canDrainFluidType(Lnet/minecraftforge/fluids/FluidStack;)Z");
        return false;
    }
}
