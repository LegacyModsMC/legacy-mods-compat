package legacybridge.facade;

import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.FluidTank;
import legacybridge.v1122.net.minecraftforge.fluids.FluidUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FluidUtilTest {
    @Test
    void transferMovesWhatTheDestinationTakes() {
        var source = new FluidTank(new FluidStack(FluidRegistry.WATER, 3000), 4000);
        var dest = new FluidTank(1000);
        var moved = FluidUtil.tryFluidTransfer(dest, source, 5000, true);
        assertEquals(1000, moved.amount);
        assertEquals(2000, source.getFluidAmount());
        assertEquals(1000, dest.getFluidAmount());
        assertNull(FluidUtil.tryFluidTransfer(dest, source, 5000, true)); // full
        var lava = new FluidTank(new FluidStack(FluidRegistry.LAVA, 1000), 1000);
        assertNull(FluidUtil.tryFluidTransfer(source, lava, 1000, false)); // a tank holds one fluid
    }

    @Test
    void tankPropertiesDescribeTheContents() {
        var p = new legacybridge.v1122.net.minecraftforge.fluids.capability.FluidTankProperties(new FluidStack(FluidRegistry.WATER, 500), 1000);
        assertEquals(500, p.getContents().amount);
        assertEquals(1000, p.getCapacity());
        p.getContents().amount = 1; // a copy each time
        assertEquals(500, p.getContents().amount);
        assertEquals(true, p.canFill() && p.canDrainFluidType(null));
    }
}
