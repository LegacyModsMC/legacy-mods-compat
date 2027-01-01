package legacybridge.v1122.net.minecraftforge.fluids;

import legacybridge.facade.Stub;

public interface IFluidTank {
    default FluidStack getFluid() {
        Stub.hit("IFluidTank.getFluid()Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
    default int getFluidAmount() {
        Stub.hit("IFluidTank.getFluidAmount()I");
        return 0;
    }
    default int getCapacity() {
        Stub.hit("IFluidTank.getCapacity()I");
        return 0;
    }
    default FluidTankInfo getInfo() {
        return new FluidTankInfo(this); // as every Forge tank does; null stopped Thaumcraft's spa for good
    }
    default int fill(FluidStack p0, boolean p1) {
        Stub.hit("IFluidTank.fill(Lnet/minecraftforge/fluids/FluidStack;Z)I");
        return 0;
    }
    default FluidStack drain(int p0, boolean p1) {
        Stub.hit("IFluidTank.drain(IZ)Lnet/minecraftforge/fluids/FluidStack;");
        return null;
    }
}
