package legacybridge.v1122.net.minecraftforge.event.terraingen;

import java.util.Random;
import legacybridge.v1122.net.minecraft.world.World;

public abstract class TerrainGen {
    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static void post(legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event event) {
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.TERRAIN_GEN_BUS.post(event, (mod, ex) -> {
            if (FAILED.add(mod + event.getClass().getName() + ex.getClass().getName()))
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy {} handler of {} failed (logged once)", event.getClass().getSimpleName(), mod, ex);
        });
    }
    /** May this step of populating a chunk go ahead? */
    public static boolean populate(legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p0, World p1, Random p2, int p3, int p4, boolean p5, PopulateChunkEvent.Populate.EventType p6) {
        var event = new PopulateChunkEvent.Populate(p0, p1, p2, p3, p4, p5, p6);
        post(event);
        return event.getResult() != legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DENY;
    }
    protected TerrainGen() {}
    /** no handler refuses it. shortcut: SaplingGrowTreeEvent isn't posted */
    public static boolean saplingGrowTree(World p0, Random p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) { return true; }
    /** shortcut: the Forge event isn't posted; as 1.12.2 with no handler refusing */
    public static boolean decorate(World p0, Random p1, legacybridge.v1122.net.minecraft.util.math.ChunkPos p2, DecorateBiomeEvent.Decorate.EventType p3) { return true; }
    /** shortcut: the Forge event isn't posted; as 1.12.2 with no handler refusing */
    public static boolean generateOre(World p0, Random p1, legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator p2, legacybridge.v1122.net.minecraft.util.math.BlockPos p3, OreGenEvent.GenerateMinable.EventType p4) { return true; }
    /** The noise generators as handlers left them */
    public static <T extends InitNoiseGensEvent.Context> T getModdedNoiseGenerators(World p0, Random p1, T p2) {
        var event = new InitNoiseGensEvent<T>(p0, p1, p2);
        post(event);
        return event.getNewValues();
    }
}
