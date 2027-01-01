package legacybridge.v1122.net.minecraftforge.fluids.capability;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;

public interface IFluidHandler {
    default IFluidTankProperties[] getTankProperties() {
        Stub.hit("IFluidHandler.getTankProperties()[Lnet/minecraftforge/fluids/capability/IFluidTankProperties;");
        return null;
    }
    default int fill(FluidStack p0, boolean p1) {
        Stub.hit("IFluidHandler.fill(Lnet/minecraftforge/fluids/FluidStack;Z)I");
        return 0;
    }
    default FluidStack drain(FluidStack p0, boolean p1) {
        Stub.hit("IFluidHandler.drain(Lnet/minecraftforge/fluids/FluidStack;Z)Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
    default FluidStack drain(int p0, boolean p1) {
        Stub.hit("IFluidHandler.drain(IZ)Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
}
