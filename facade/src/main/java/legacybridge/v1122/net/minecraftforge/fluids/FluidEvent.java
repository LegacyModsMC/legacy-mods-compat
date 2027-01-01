package legacybridge.v1122.net.minecraftforge.fluids;

public class FluidEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected FluidEvent() {}

    public static class FluidSpilledEvent extends FluidEvent {
        public FluidSpilledEvent(FluidStack p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) {
            legacybridge.facade.Stub.hit("FluidEvent$FluidSpilledEvent.<init>(Lnet/minecraftforge/fluids/FluidStack;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V");
        }
        protected FluidSpilledEvent() {}
    }
}
