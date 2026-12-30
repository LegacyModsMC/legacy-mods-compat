package legacybridge.v1122.net.minecraftforge.common;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSetMultimap;
import com.google.common.collect.ListMultimap;
import legacybridge.facade.world.BridgedWorld;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.nbt.NBTTagList;
import legacybridge.v1122.net.minecraft.util.math.ChunkPos;
import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraft.world.storage.WorldSavedData;
import legacybridge.v1122.net.minecraftforge.fml.common.FMLCommonHandler;
import legacybridge.v1122.net.minecraftforge.fml.common.ModContainer;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Forge 1.12.2's chunk tickets (IC2's chunk loader, BuildCraft's quarry, ChickenChunks): a mod asks for a ticket in a
 * world and forces chunks with it; a chunk stays loaded while any ticket holds it. Tickets are saved with their world, and
 * when it loads each mod gets its own back in its callback, which forces the chunks it still wants.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ForgeChunkManager {
    /** 1.12.2's default limits. shortcut: only reported, never enforced (mods' own limits in getConfig aren't read) */
    private static final int MAX_TICKETS = 200, MAX_CHUNKS = 25, MAX_PLAYER_TICKETS = 500;
    private static final Map<Object, LoadingCallback> CALLBACKS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<World, Saved> OPEN = new HashMap<>();

    public static void setForcedChunkLoadingCallback(Object mod, LoadingCallback callback) { if (mod != null && callback != null) CALLBACKS.put(mod, callback); }
    public static int getMaxChunkDepthFor(String modId) { return MAX_CHUNKS; }
    public static synchronized int ticketCountAvailableFor(Object mod, World world) {
        String id = modId(mod);
        return MAX_TICKETS - (int) of(world).tickets.stream().filter(t -> t.player == null && t.modId.equals(id)).count();
    }
    public static synchronized int ticketCountAvailableFor(String player) {
        return MAX_PLAYER_TICKETS - (int) OPEN.values().stream().flatMap(s -> s.tickets.stream()).filter(t -> player.equals(t.player)).count();
    }
    public static Ticket requestTicket(Object mod, World world, Type type) { return request(mod, null, world, type); }
    public static Ticket requestPlayerTicket(Object mod, String player, World world, Type type) { return request(mod, player, world, type); }
    private static synchronized Ticket request(Object mod, String player, World world, Type type) {
        if (world == null || world.field_72995_K) return null;
        Ticket t = new Ticket(modId(mod), player, world, type);
        of(world).tickets.add(t);
        return t;
    }
    public static synchronized void releaseTicket(Ticket t) {
        if (t == null) return;
        for (var c : List.copyOf(t.chunks)) unforceChunk(t, c);
        Saved s = OPEN.get(t.world);
        if (s != null && s.tickets.remove(t)) s.func_76185_a();
    }
    public static synchronized void forceChunk(Ticket t, ChunkPos pos) {
        if (t == null || pos == null || !t.chunks.add(pos)) return;
        var held = of(t.world).held.computeIfAbsent(pos, p -> new LinkedHashSet<>());
        held.add(t);
        if (held.size() == 1 && t.world instanceof BridgedWorld w) w.legacyBridgeForceChunk(pos.field_77276_a, pos.field_77275_b, true);
        ForgeHooks.legacyBridgePost(new ForceChunkEvent(t, pos));
    }
    /** reorderChunk: to the end of the ticket's list */
    public static synchronized void reorderChunk(Ticket t, ChunkPos pos) { if (t != null && t.chunks.remove(pos)) t.chunks.add(pos); }
    public static synchronized void unforceChunk(Ticket t, ChunkPos pos) {
        if (t == null || pos == null || !t.chunks.remove(pos)) return;
        Saved s = OPEN.get(t.world);
        var held = s == null ? null : s.held.get(pos);
        if (held == null) return; // the world has closed
        held.remove(t);
        if (held.isEmpty()) {
            s.held.remove(pos);
            if (t.world instanceof BridgedWorld w) w.legacyBridgeForceChunk(pos.field_77276_a, pos.field_77275_b, false);
        }
        ForgeHooks.legacyBridgePost(new UnforceChunkEvent(t, pos));
    }
    /** every forced chunk of a world, with the tickets that hold it */
    public static synchronized ImmutableSetMultimap getPersistentChunksFor(World world) {
        var out = ImmutableSetMultimap.<ChunkPos, Ticket>builder();
        Saved s = OPEN.get(world);
        if (s != null) s.held.forEach(out::putAll);
        return out.build();
    }
    private static String modId(Object mod) {
        ModContainer c = mod instanceof ModContainer m ? m : FMLCommonHandler.instance().findContainerFor(mod);
        return c == null ? "" : c.getModId();
    }
    protected ForgeChunkManager() {}

    // ---- Legacy Mods Compat internals (not 1.12.2 API)

    /** The world has loaded (before mods hear of it, as in 1.12.2): each mod gets its saved tickets. A missing mod's are dropped. */
    public static synchronized void legacyBridgeLoad(World world) {
        if (world.field_72995_K) return;
        Saved s = of(world);
        NBTTagList saved = s.closed.func_150295_c("tickets", 10);
        s.closed = new NBTTagCompound();
        for (var entry : CALLBACKS.entrySet()) {
            String id = modId(entry.getKey());
            LoadingCallback callback = entry.getValue();
            List<Ticket> own = new java.util.ArrayList<>();
            ListMultimap<String, Ticket> players = ArrayListMultimap.create();
            for (int i = 0; i < saved.func_74745_c(); i++) {
                NBTTagCompound n = saved.func_150305_b(i);
                if (!n.func_74779_i("mod").equals(id)) continue;
                Ticket t = new Ticket(id, n.func_74764_b("player") ? n.func_74779_i("player") : null, world, Type.NORMAL);
                t.modData = n.func_74775_l("data");
                if (t.player == null) own.add(t); else players.put(t.player, t);
            }
            if (!own.isEmpty()) {
                if (callback instanceof OrderedLoadingCallback o) own = o.ticketsLoaded(ImmutableList.copyOf(own), world, MAX_TICKETS);
                s.tickets.addAll(own);
                callback.ticketsLoaded(ImmutableList.copyOf(own), world);
            }
            if (!players.isEmpty()) {
                if (callback instanceof PlayerOrderedLoadingCallback o) players = o.playerTicketsLoaded(players, world);
                s.tickets.addAll(players.values());
                callback.ticketsLoaded(ImmutableList.copyOf(players.values()), world);
            }
        }
    }
    /** The world closes (before mods hear of it: some let go of their tickets then, after 1.12.2 had saved them). */
    public static synchronized void legacyBridgeUnload(World world) {
        Saved s = OPEN.remove(world);
        if (s == null) return;
        boolean dirty = s.func_76188_b();
        s.closed = s.func_189551_b(new NBTTagCompound());
        s.tickets.clear();
        s.held.clear();
        s.func_76186_a(dirty);
    }
    private static Saved of(World world) {
        return OPEN.computeIfAbsent(world, w -> {
            var store = w.getPerWorldStorage();
            var s = (Saved) store.func_75742_a(Saved.class, "forcedchunks");
            if (s == null) store.func_75745_a("forcedchunks", s = new Saved("forcedchunks"));
            return s;
        });
    }

    /** One world's tickets. */
    public static class Saved extends WorldSavedData {
        final Set<Ticket> tickets = new LinkedHashSet<>();
        final Map<ChunkPos, Set<Ticket>> held = new LinkedHashMap<>();
        /** as saved, while the world is closed */
        NBTTagCompound closed = new NBTTagCompound();
        public Saved(String name) { super(name); }
        /** a mod may change its ticket's data at any time */
        @Override public boolean func_76188_b() { return super.func_76188_b() || !tickets.isEmpty(); }
        @Override public void func_76184_a(NBTTagCompound nbt) { closed = nbt; }
        @Override public NBTTagCompound func_189551_b(NBTTagCompound nbt) {
            synchronized (ForgeChunkManager.class) {
                if (closed.func_74764_b("tickets")) return closed;
                NBTTagList list = new NBTTagList();
                for (Ticket t : tickets) {
                    if (t.type == Type.ENTITY) continue; // shortcut: 1.12.2 gave these back once their entity had loaded; save them when a mod needs that
                    NBTTagCompound n = new NBTTagCompound();
                    n.func_74778_a("mod", t.modId);
                    if (t.player != null) n.func_74778_a("player", t.player);
                    n.func_74782_a("data", t.modData.func_74737_b());
                    list.func_74742_a(n);
                }
                nbt.func_74782_a("tickets", list);
                return nbt;
            }
        }
    }

    public interface LoadingCallback {
        default void ticketsLoaded(List tickets, World world) {}
    }
    /** chooses which saved tickets it keeps */
    public interface OrderedLoadingCallback extends LoadingCallback {
        List ticketsLoaded(List tickets, World world, int maxTicketCount);
    }
    public interface PlayerOrderedLoadingCallback extends LoadingCallback {
        ListMultimap playerTicketsLoaded(ListMultimap tickets, World world);
    }

    public static class Ticket {
        public World world;
        private final String modId, player;
        private final Type type;
        private NBTTagCompound modData = new NBTTagCompound();
        private int depth = MAX_CHUNKS;
        final LinkedHashSet<ChunkPos> chunks = new LinkedHashSet<>();
        Ticket(String modId, String player, World world, Type type) { this.modId = modId; this.player = player; this.world = world; this.type = type; }
        public NBTTagCompound getModData() { return modData; }
        public ImmutableSet getChunkList() { return ImmutableSet.copyOf(chunks); }
        public int getMaxChunkListDepth() { return MAX_CHUNKS; }
        public int getChunkListDepth() { return depth; }
        public Type getType() { return type; }
        public String getModId() { return modId; }
        public String getPlayerName() { return player; }
        public boolean isPlayerTicket() { return player != null; }
        // shortcut: an ENTITY ticket is not released when its entity dies (Portal Gun releases its own); do it here if a mod leaks tickets
        private Entity entity;
        public void bindEntity(Entity e) { entity = e; }
        public Entity getEntity() { return entity; }
        protected Ticket() { this("", null, null, Type.NORMAL); }
    }

    public static class ForceChunkEvent extends Event {
        private final Ticket ticket;
        private final ChunkPos location;
        public ForceChunkEvent(Ticket ticket, ChunkPos location) { this.ticket = ticket; this.location = location; }
        public Ticket getTicket() { return ticket; }
        public ChunkPos getLocation() { return location; }
    }
    public static class UnforceChunkEvent extends Event {
        private final Ticket ticket;
        private final ChunkPos location;
        public UnforceChunkEvent(Ticket ticket, ChunkPos location) { this.ticket = ticket; this.location = location; }
        public Ticket getTicket() { return ticket; }
        public ChunkPos getLocation() { return location; }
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
