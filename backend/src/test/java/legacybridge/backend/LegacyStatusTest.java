package legacybridge.backend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LegacyStatusTest {
    @Test
    void aPlayerReadsWhatFailedWithoutThePlaceInTheCode() {
        String text = LegacyStatus.text("Oil Mod", "preInit: NullPointerException: no \"tank\" @ oil.Mod.pre(Mod.java:7) <- oil.X");
        assertEquals("Oil Mod (1.12.2 mod) did not load properly: some or all of it won't work\n\u00a77preInit: NullPointerException: no \"tank\"", text);
        assertTrue(LegacyStatus.text("Oil Mod", "init: " + "x".repeat(5000)).length() < 300);
    }
}
