package legacybridge.v1122.net.minecraftforge.event.terraingen;

import java.util.Random;
import legacybridge.v1122.net.minecraft.world.World;

public class PopulateChunkEvent extends ChunkGeneratorEvent {
    private World world;
    private Random rand;
    private int chunkX, chunkZ;
    public World getWorld() { return world; }
    public Random getRand() { return rand; }
    public int getChunkX() { return chunkX; }
    public int getChunkZ() { return chunkZ; }
    /** shortcut: the bridge has no villages, so always false */
    public boolean isHasVillageGenerated() { return false; }
    /** The bridge's chunk generation (GameRegistry.legacyBridgeGenerate) posts Pre and Post around the mods' world generators. */
    public static void legacyBridgeFill(PopulateChunkEvent e, World world, Random rand, int cx, int cz) {
        e.world = world; e.rand = rand; e.chunkX = cx; e.chunkZ = cz;
    }
    protected PopulateChunkEvent() {}
    private PopulateChunkEvent(legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator gen) { super(gen); }

    /** Before each step of populating (TerrainGen.populate, on TERRAIN_GEN_BUS): DENY skips the step. */
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
    public static class Populate extends PopulateChunkEvent {
        private EventType type;
        public Populate(legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator gen, World world, Random rand, int chunkX, int chunkZ, boolean hasVillageGenerated, EventType type) {
            super(gen); legacyBridgeFill(this, world, rand, chunkX, chunkZ); this.type = type;
        }
        protected Populate() {}
        public EventType getType() { return type; }

        public enum EventType {
            DUNGEON, FIRE, GLOWSTONE, ICE, LAKE, LAVA, NETHER_LAVA, NETHER_LAVA2, NETHER_MAGMA, ANIMALS, CUSTOM;
        }
    }

    public static class Post extends PopulateChunkEvent {
        public Post() {}
    }

    public static class Pre extends PopulateChunkEvent {
        public Pre() {}
    }
}
