package legacybridge.v1122.net.minecraftforge.fluids.capability;

public interface IFluidTankProperties {
    default int getCapacity() {
        legacybridge.facade.Stub.hit("IFluidTankProperties.getCapacity()I");
        return 0;
    }
}
