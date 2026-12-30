package legacybridge.facade;

import com.google.common.collect.ListMultimap;
import legacybridge.v1122.net.minecraft.util.math.ChunkPos;
import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraft.world.storage.MapStorage;
import legacybridge.v1122.net.minecraftforge.common.ForgeChunkManager;
import legacybridge.v1122.net.minecraftforge.common.ForgeChunkManager.Ticket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ForgeChunkManagerTest {
    /** One dimension: each new object is the same save opened again. */
    static class Dimension extends World {
        final MapStorage store;
        Dimension(MapStorage store) { this.store = store; }
        @Override public MapStorage getPerWorldStorage() { return store; }
    }
    /** Keeps every ticket and forces the chunk its data names, but gives up player tickets of "gone". */
    static class Mod implements ForgeChunkManager.PlayerOrderedLoadingCallback {
        final List<Ticket> got = new ArrayList<>();
        @Override public ListMultimap playerTicketsLoaded(ListMultimap tickets, World world) { tickets.removeAll("gone"); return tickets; }
        @Override public void ticketsLoaded(List tickets, World world) {
            for (Object o : tickets) { Ticket t = (Ticket) o; got.add(t); ForgeChunkManager.forceChunk(t, new ChunkPos(t.getModData().func_74762_e("x"), 0)); }
        }
    }

    @Test
    void ticketsComeBackWhenTheWorldLoadsAgain() {
        MapStorage store = new MapStorage((java.nio.file.Path) null);
        World world = new Dimension(store);
        Mod mod = new Mod();
        ForgeChunkManager.setForcedChunkLoadingCallback(mod, mod);
        ForgeChunkManager.legacyBridgeLoad(world);
        assertTrue(mod.got.isEmpty(), "a new world has none");

        Ticket block = ForgeChunkManager.requestTicket(mod, world, ForgeChunkManager.Type.NORMAL);
        Ticket player = ForgeChunkManager.requestPlayerTicket(mod, "Ann", world, ForgeChunkManager.Type.NORMAL);
        Ticket gone = ForgeChunkManager.requestPlayerTicket(mod, "gone", world, ForgeChunkManager.Type.NORMAL);
        Ticket released = ForgeChunkManager.requestTicket(mod, world, ForgeChunkManager.Type.NORMAL);
        for (Ticket t : List.of(block, player, gone)) { t.getModData().func_74768_a("x", 7); ForgeChunkManager.forceChunk(t, new ChunkPos(7, 0)); }
        ForgeChunkManager.releaseTicket(released);
        assertEquals(199, ForgeChunkManager.ticketCountAvailableFor(mod, world));
        assertEquals(499, ForgeChunkManager.ticketCountAvailableFor("Ann"));
        assertEquals(3, ForgeChunkManager.getPersistentChunksFor(world).get(new ChunkPos(7, 0)).size());
        ForgeChunkManager.unforceChunk(block, new ChunkPos(7, 0));
        assertEquals(2, ForgeChunkManager.getPersistentChunksFor(world).size());

        ForgeChunkManager.legacyBridgeUnload(world);
        ForgeChunkManager.releaseTicket(block); // a mod tidying up after the world was saved loses nothing
        assertTrue(ForgeChunkManager.getPersistentChunksFor(world).isEmpty());

        World again = new Dimension(store);
        ForgeChunkManager.legacyBridgeLoad(again);
        assertEquals(2, mod.got.size());
        assertNull(mod.got.get(0).getPlayerName());
        assertEquals("Ann", mod.got.get(1).getPlayerName());
        assertEquals(2, ForgeChunkManager.getPersistentChunksFor(again).get(new ChunkPos(7, 0)).size());
        ForgeChunkManager.legacyBridgeUnload(again);
    }
}
