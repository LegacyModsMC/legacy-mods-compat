package legacybridge.v1122.net.minecraftforge.event.world;

/** Forge 1.12.2: a player starts or stops seeing a chunk (server). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChunkWatchEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk;
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player;
    protected ChunkWatchEvent() {}
    public ChunkWatchEvent(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) { this.chunk = chunk; this.player = player; }
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP getPlayer() { return player; }
    public legacybridge.v1122.net.minecraft.world.chunk.Chunk getChunkInstance() { return chunk; }
    public legacybridge.v1122.net.minecraft.util.math.ChunkPos getChunk() { return new legacybridge.v1122.net.minecraft.util.math.ChunkPos(chunk.field_76635_g, chunk.field_76647_h); }

    public static class Watch extends ChunkWatchEvent {
        protected Watch() {}
        public Watch(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) { super(chunk, player); }
    }
    public static class UnWatch extends ChunkWatchEvent {
        protected UnWatch() {}
        public UnWatch(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) { super(chunk, player); }
    }
}
