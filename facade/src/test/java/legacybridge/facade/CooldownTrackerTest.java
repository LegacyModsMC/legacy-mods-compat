package legacybridge.facade;

import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.util.CooldownTracker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CooldownTrackerTest {
    @Test
    void cooldownRunsAndClears() {
        CooldownTracker t = new CooldownTracker();
        Item shuriken = new Item(), other = new Item();
        assertFalse(t.func_185141_a(shuriken));
        t.func_185145_a(shuriken, 200); // 10 s
        assertTrue(t.func_185141_a(shuriken));
        assertFalse(t.func_185141_a(other));
        float left = t.func_185143_a(shuriken, 0F);
        assertTrue(left > 0.9F && left <= 1F, "just started: " + left);
        t.func_185144_a();
        assertTrue(t.func_185141_a(shuriken), "tick keeps a running cooldown");
        t.func_185145_a(other, 0);
        t.func_185144_a();
        assertFalse(t.func_185141_a(other), "a zero cooldown is over");
    }
}
