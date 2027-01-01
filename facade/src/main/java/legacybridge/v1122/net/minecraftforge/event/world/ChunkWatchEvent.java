package legacybridge.v1122.net.minecraftforge.event.world;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP;
import legacybridge.v1122.net.minecraft.world.chunk.Chunk;

/** Forge 1.12.2: a player starts or stops seeing a chunk (server). */
public class ChunkWatchEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private Chunk chunk;
    private EntityPlayerMP player;
    protected ChunkWatchEvent() {}
    public ChunkWatchEvent(Chunk chunk, EntityPlayerMP player) { this.chunk = chunk; this.player = player; }
    public EntityPlayerMP getPlayer() { return player; }
    public Chunk getChunkInstance() { return chunk; }
    public legacybridge.v1122.net.minecraft.util.math.ChunkPos getChunk() { return new legacybridge.v1122.net.minecraft.util.math.ChunkPos(chunk.field_76635_g, chunk.field_76647_h); }

    public static class Watch extends ChunkWatchEvent {
        protected Watch() {}
        public Watch(Chunk chunk, EntityPlayerMP player) { super(chunk, player); }
    }
    public static class UnWatch extends ChunkWatchEvent {
        protected UnWatch() {}
        public UnWatch(Chunk chunk, EntityPlayerMP player) { super(chunk, player); }
    }
}
