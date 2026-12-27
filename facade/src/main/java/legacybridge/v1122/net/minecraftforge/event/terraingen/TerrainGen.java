// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.terraingen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class TerrainGen {
    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static void post(legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event event) {
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.TERRAIN_GEN_BUS.post(event, (mod, ex) -> {
            if (FAILED.add(mod + event.getClass().getName() + ex.getClass().getName()))
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy {} handler of {} failed (logged once)", event.getClass().getSimpleName(), mod, ex);
        });
    }
    /** May this step of populating a chunk go ahead? */
    public static boolean populate(legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p0, legacybridge.v1122.net.minecraft.world.World p1, java.util.Random p2, int p3, int p4, boolean p5, legacybridge.v1122.net.minecraftforge.event.terraingen.PopulateChunkEvent.Populate.EventType p6) {
        var event = new PopulateChunkEvent.Populate(p0, p1, p2, p3, p4, p5, p6);
        post(event);
        return event.getResult() != legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DENY;
    }
    protected TerrainGen() {}
    /** no handler refuses it. shortcut: SaplingGrowTreeEvent isn't posted */
    public static boolean saplingGrowTree(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) { return true; }
    // ---- added by tools/stubgen --merge
    /** shortcut: the Forge event isn't posted; as 1.12.2 with no handler refusing */
    public static boolean decorate(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.ChunkPos p2, legacybridge.v1122.net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType p3) { return true; }
    /** shortcut: the Forge event isn't posted; as 1.12.2 with no handler refusing */
    public static boolean generateOre(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator p2, legacybridge.v1122.net.minecraft.util.math.BlockPos p3, legacybridge.v1122.net.minecraftforge.event.terraingen.OreGenEvent.GenerateMinable.EventType p4) { return true; }
    // ---- added by tools/stubgen --merge
    /** The noise generators as handlers left them */
    public static <T extends InitNoiseGensEvent.Context> T getModdedNoiseGenerators(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, T p2) {
        var event = new InitNoiseGensEvent<T>(p0, p1, p2);
        post(event);
        return event.getNewValues();
    }
}
