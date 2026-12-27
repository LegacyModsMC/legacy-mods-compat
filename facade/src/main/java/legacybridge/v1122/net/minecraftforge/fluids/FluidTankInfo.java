package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidTankInfo {
    public legacybridge.v1122.net.minecraftforge.fluids.FluidStack fluid;
    public int capacity;
    protected FluidTankInfo() {}
    public FluidTankInfo(legacybridge.v1122.net.minecraftforge.fluids.FluidStack fluid, int capacity) { this.fluid = fluid; this.capacity = capacity; }
    public FluidTankInfo(legacybridge.v1122.net.minecraftforge.fluids.IFluidTank tank) { this.fluid = tank.getFluid(); this.capacity = tank.getCapacity(); }
}
