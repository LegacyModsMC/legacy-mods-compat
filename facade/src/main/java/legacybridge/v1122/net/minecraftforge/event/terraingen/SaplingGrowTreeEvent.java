package legacybridge.v1122.net.minecraftforge.event.terraingen;

import java.util.Random;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

public class SaplingGrowTreeEvent extends legacybridge.v1122.net.minecraftforge.event.world.WorldEvent {
    private final BlockPos pos;
    private final Random rand;
    public SaplingGrowTreeEvent(legacybridge.v1122.net.minecraft.world.World world, Random rand, BlockPos pos) { super(world); this.rand = rand; this.pos = pos; }
    public BlockPos getPos() { return pos; }
    public Random getRand() { return rand; }
    protected SaplingGrowTreeEvent() { this(null, null, null); }
}
