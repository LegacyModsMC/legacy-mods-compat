// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.terraingen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SaplingGrowTreeEvent extends legacybridge.v1122.net.minecraftforge.event.world.WorldEvent {
    private final legacybridge.v1122.net.minecraft.util.math.BlockPos pos;
    private final java.util.Random rand;
    public SaplingGrowTreeEvent(legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { super(world); this.rand = rand; this.pos = pos; }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos getPos() { return pos; }
    public java.util.Random getRand() { return rand; }
    protected SaplingGrowTreeEvent() { this(null, null, null); }
}
