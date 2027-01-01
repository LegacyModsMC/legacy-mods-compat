package legacybridge.v1122.net.minecraftforge.fluids;

public class FluidTankInfo {
    public FluidStack fluid;
    public int capacity;
    protected FluidTankInfo() {}
    public FluidTankInfo(FluidStack fluid, int capacity) { this.fluid = fluid; this.capacity = capacity; }
    public FluidTankInfo(IFluidTank tank) { this.fluid = tank.getFluid(); this.capacity = tank.getCapacity(); }
}
