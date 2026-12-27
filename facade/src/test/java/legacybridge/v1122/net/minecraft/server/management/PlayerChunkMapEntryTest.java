package legacybridge.v1122.net.minecraft.server.management;

import legacybridge.facade.world.BridgedPlayer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PlayerChunkMapEntryTest {
    @Test
    void predicateRunsForEveryWatcher() {
        var a = new BridgedPlayer(null, "a", UUID.randomUUID());
        var b = new BridgedPlayer(null, "b", UUID.randomUUID());
        var entry = new PlayerChunkMapEntry(List.of(a, b), 0, 0);
        List<Object> seen = new ArrayList<>();
        // BuildCraft's MessageUtil.sendToAllWatching: range 0, the predicate sends and returns true
        assertFalse(entry.func_187271_a(0, p -> { seen.add(p); return true; }));
        assertEquals(List.of(a, b), seen);
        assertTrue(entry.func_187271_a(100, p -> true)); // players at 0,0 are near chunk 0,0's centre
        assertFalse(entry.func_187271_a(100, p -> false));
    }
}
