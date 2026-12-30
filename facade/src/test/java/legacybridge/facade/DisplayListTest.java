package legacybridge.facade;

import legacybridge.facade.client.LegacyRender;
import legacybridge.facade.client.LegacyWorldRender;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DisplayListTest {
    /** Recording draws nothing; each call draws the recorded quads where the matrix then is. */
    @Test void listReplaysAtTheCurrentPlace() {
        LegacyWorldRender.begin();
        int id = LegacyWorldRender.genLists(1);
        LegacyWorldRender.translate(100, 0, 0); // not part of the list
        LegacyWorldRender.newList(id, 0x1300);
        LegacyWorldRender.quad(new float[] {0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0}, new float[8]);
        LegacyWorldRender.endList();
        assertEquals(0, LegacyWorldRender.count());
        LegacyWorldRender.callList(id);
        LegacyWorldRender.callList(id);
        assertEquals(2, LegacyWorldRender.end().size());
    }

    /** A list recorded while light was being added keeps its own fading: called with ordinary blending it is a faint tint (Mystcraft's rainbow was solid and dark). */
    @Test void aListKeepsItsFading() {
        LegacyWorldRender.begin();
        int id = LegacyWorldRender.genLists(1);
        LegacyRender.blend = LegacyRender.additive = true;
        LegacyWorldRender.newList(id, 0x1300);
        LegacyRender.r = 200 / 255F; LegacyRender.g = LegacyRender.b = 0; LegacyRender.a = 0.2F;
        LegacyWorldRender.quad(new float[] {0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0}, new float[8]);
        LegacyWorldRender.endList();
        LegacyRender.additive = false;
        LegacyWorldRender.callList(id);
        LegacyRender.additive = true;
        LegacyWorldRender.callList(id);
        var drawn = LegacyWorldRender.end();
        assertEquals(0x33C80000, drawn.get(0).argb());
        assertEquals(0xFF280000, drawn.get(1).argb());
        LegacyRender.r = LegacyRender.g = LegacyRender.b = LegacyRender.a = 1;
    }
}
