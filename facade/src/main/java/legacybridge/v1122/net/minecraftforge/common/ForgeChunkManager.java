// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common;

/**
 * Forge 1.12.2's chunk tickets (IC2's chunk loader): a mod asks for a ticket in a world and forces chunks with it; a chunk
 * stays loaded while any ticket holds it. shortcut: tickets aren't saved, so the callback never gets old ones back;
 * today's forced chunks persist by themselves, and mods like IC2 ask again when their block loads. Save tickets
 * when a mod relies on ticketsLoaded to restore them.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ForgeChunkManager {
    private static final java.util.Map<Object, LoadingCallback> CALLBACKS = new java.util.concurrent.ConcurrentHashMap<>();
    /** per world, per chunk: how many tickets force it */
    private static final java.util.Map<legacybridge.v1122.net.minecraft.world.World, java.util.Map<Long, Integer>> HELD = new java.util.WeakHashMap<>();

    public static void setForcedChunkLoadingCallback(java.lang.Object mod, LoadingCallback callback) { if (mod != null && callback != null) CALLBACKS.put(mod, callback); }
    /** 1.12.2's default maximumChunksPerTicket */
    public static int getMaxChunkDepthFor(java.lang.String modId) { return 25; }
    public static Ticket requestTicket(java.lang.Object mod, legacybridge.v1122.net.minecraft.world.World world, Type type) {
        return world == null || world.field_72995_K ? null : new Ticket(world, type);
    }
    public static synchronized void releaseTicket(Ticket t) {
        if (t == null) return;
        for (var c : java.util.List.copyOf(t.chunks)) unforceChunk(t, c);
    }
    public static synchronized void forceChunk(Ticket t, legacybridge.v1122.net.minecraft.util.math.ChunkPos pos) {
        if (t == null || pos == null || !t.chunks.add(pos)) return;
        var held = HELD.computeIfAbsent(t.world, w -> new java.util.HashMap<>());
        if (held.merge(key(pos), 1, Integer::sum) == 1 && t.world instanceof legacybridge.facade.world.BridgedWorld w) w.legacyBridgeForceChunk(pos.field_77276_a, pos.field_77275_b, true);
    }
    public static void reorderChunk(Ticket t, legacybridge.v1122.net.minecraft.util.math.ChunkPos pos) {}
    public static synchronized void unforceChunk(Ticket t, legacybridge.v1122.net.minecraft.util.math.ChunkPos pos) {
        if (t == null || pos == null || !t.chunks.remove(pos)) return;
        var held = HELD.get(t.world);
        if (held == null) return;
        Integer left = held.computeIfPresent(key(pos), (k, n) -> n > 1 ? n - 1 : null);
        if (left == null && t.world instanceof legacybridge.facade.world.BridgedWorld w) w.legacyBridgeForceChunk(pos.field_77276_a, pos.field_77275_b, false);
    }
    private static long key(legacybridge.v1122.net.minecraft.util.math.ChunkPos p) { return ((long) p.field_77276_a << 32) ^ (p.field_77275_b & 0xFFFFFFFFL); }
    protected ForgeChunkManager() {}

    public interface LoadingCallback {
        default void ticketsLoaded(java.util.List tickets, legacybridge.v1122.net.minecraft.world.World world) {}
    }

    public static class Ticket {
        public legacybridge.v1122.net.minecraft.world.World world;
        private final Type type;
        private final legacybridge.v1122.net.minecraft.nbt.NBTTagCompound modData = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        final java.util.LinkedHashSet<legacybridge.v1122.net.minecraft.util.math.ChunkPos> chunks = new java.util.LinkedHashSet<>();
        Ticket(legacybridge.v1122.net.minecraft.world.World world, Type type) { this.world = world; this.type = type; }
        public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound getModData() { return modData; }
        public com.google.common.collect.ImmutableSet getChunkList() { return com.google.common.collect.ImmutableSet.copyOf(chunks); }
        public int getMaxChunkListDepth() { return 25; }
        public Type getType() { return type; }
        // shortcut: an ENTITY ticket is not released when its entity dies (Portal Gun releases its own); do it here if a mod leaks tickets
        private legacybridge.v1122.net.minecraft.entity.Entity entity;
        public void bindEntity(legacybridge.v1122.net.minecraft.entity.Entity e) { entity = e; }
        public legacybridge.v1122.net.minecraft.entity.Entity getEntity() { return entity; }
        protected Ticket() { this.type = Type.NORMAL; }
    }

    public enum Type {
        NORMAL, ENTITY;
    }
    public static void syncConfigDefaults() {}
    private static legacybridge.v1122.net.minecraftforge.common.config.Configuration config;
    /** getConfig: Forge's forgeChunkLoading.cfg, where mods add their own ticket limits. shortcut: the limits aren't enforced. */
    public static synchronized legacybridge.v1122.net.minecraftforge.common.config.Configuration getConfig() {
        if (config == null) config = new legacybridge.v1122.net.minecraftforge.common.config.Configuration(new java.io.File(legacybridge.facade.backend.Backend.Holder.get().configDir().toFile(), "forgeChunkLoading.cfg"));
        return config;
    }
}
