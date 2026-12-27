// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.terraingen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PopulateChunkEvent extends legacybridge.v1122.net.minecraftforge.event.terraingen.ChunkGeneratorEvent {
    private legacybridge.v1122.net.minecraft.world.World world;
    private java.util.Random rand;
    private int chunkX, chunkZ;
    public legacybridge.v1122.net.minecraft.world.World getWorld() { return world; }
    public java.util.Random getRand() { return rand; }
    public int getChunkX() { return chunkX; }
    public int getChunkZ() { return chunkZ; }
    /** shortcut: the bridge has no villages, so always false */
    public boolean isHasVillageGenerated() { return false; }
    /** The bridge's chunk generation (GameRegistry.legacyBridgeGenerate) posts Pre and Post around the mods' world generators. */
    public static void legacyBridgeFill(PopulateChunkEvent e, legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, int cx, int cz) {
        e.world = world; e.rand = rand; e.chunkX = cx; e.chunkZ = cz;
    }
    protected PopulateChunkEvent() {}
    private PopulateChunkEvent(legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator gen) { super(gen); }

    /** Before each step of populating (TerrainGen.populate, on TERRAIN_GEN_BUS): DENY skips the step. */
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
    public static class Populate extends legacybridge.v1122.net.minecraftforge.event.terraingen.PopulateChunkEvent {
        private EventType type;
        public Populate(legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator gen, legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, int chunkX, int chunkZ, boolean hasVillageGenerated, EventType type) {
            super(gen); legacyBridgeFill(this, world, rand, chunkX, chunkZ); this.type = type;
        }
        protected Populate() {}
        public EventType getType() { return type; }

        public enum EventType {
            DUNGEON, FIRE, GLOWSTONE, ICE, LAKE, LAVA, NETHER_LAVA, NETHER_LAVA2, NETHER_MAGMA, ANIMALS, CUSTOM;
        }
    }

    public static class Post extends legacybridge.v1122.net.minecraftforge.event.terraingen.PopulateChunkEvent {
        public Post() {}
    }

    public static class Pre extends legacybridge.v1122.net.minecraftforge.event.terraingen.PopulateChunkEvent {
        public Pre() {}
    }
}
