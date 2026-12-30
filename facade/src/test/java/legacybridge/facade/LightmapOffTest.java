package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;

import legacybridge.facade.client.LegacyWorldRender;
import org.junit.jupiter.api.Test;

class LightmapOffTest {
    private static int lightOfAQuad(boolean lightmapOn) {
        LegacyWorldRender.begin();
        LegacyWorldRender.lightmapOn(lightmapOn);
        LegacyWorldRender.bufBegin(7);
        for (int i = 0; i < 4; i++) { LegacyWorldRender.bufPos(i & 1, i >> 1, 0); LegacyWorldRender.bufLight(0, 0); LegacyWorldRender.bufEnd(); }
        LegacyWorldRender.bufDraw();
        return LegacyWorldRender.end().get(0).light();
    }

    /** With the lightmap off a vertex's zero lightmap must not turn the quad black. */
    @Test void vertexLightCountsOnlyWithTheLightmapOn() {
        assertEquals(0, lightOfAQuad(true));
        assertEquals(-1, lightOfAQuad(false));
    }
}
