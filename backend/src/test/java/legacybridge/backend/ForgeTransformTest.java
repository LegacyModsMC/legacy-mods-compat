package legacybridge.backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** A Forge blockstate "transform" (Thaumcraft's thaumometer and golem press): offsets are in blocks, rotations may be turns in order. */
class ForgeTransformTest {
    @Test void offsetsScaleToSixteenthsAndTurnsBecomeAngles() {
        var d = LegacyModelFixes.displayOf(com.google.gson.JsonParser.parseString(
                "{\"gui\":{\"translation\":[0,-0.125,0],\"rotation\":[{\"x\":30},{\"y\":45}]}}")).getAsJsonObject("gui");
        assertEquals(-2, d.getAsJsonArray("translation").get(1).getAsDouble(), 1e-3);
        assertEquals(30, d.getAsJsonArray("rotation").get(0).getAsDouble(), 1e-3);
        assertEquals(45, d.getAsJsonArray("rotation").get(1).getAsDouble(), 1e-3);
    }
}
