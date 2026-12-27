package legacybridge.backend;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LegacyMpTimelineTest {
    private static LegacyMpTimeline plan(String... chosen) {
        return new LegacyMpTimeline(Set.of(chosen)).part("base", 0, 640, 1000).part("chickens", 640, 160, 1000).part("combat", 800, 200, 1000);
    }

    @Test void everythingRunsWhenNothingIsChosen() {
        var p = plan();
        for (int t = 0; t <= 1000; t++) { assertEquals(t, p.tick(t)); assertFalse(p.skips(t)); }
    }

    @Test void jumpsOverThePartsLeftOut() {
        var p = plan("combat");
        assertEquals(59, p.tick(59));
        assertEquals(800, p.tick(60)); // straight to the fight
        assertEquals(1000, p.tick(260));
        assertTrue(p.skips(120));
        assertFalse(p.skips(40));
        assertFalse(p.skips(800));
    }

    @Test void theEndIsAlwaysReached() {
        var p = plan("base");
        assertEquals(639, p.tick(639));
        assertEquals(990, p.tick(640)); // the last ticks write the reports
        assertFalse(p.skips(995));
    }
}
