package legacybridge.facade;

import legacybridge.v1122.org.lwjgl.input.Mouse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The events a 1.12.2 window reads in handleMouseInput: how far a drag went since the last one. */
class MouseTest {
    @Test
    void aDragSaysHowFarItWent() {
        Mouse.legacyBridgeEvent(100, 200, 0, 0, true);
        assertEquals(0, Mouse.getEventDX()); // a press has moved nothing, wherever the last event was
        Mouse.legacyBridgeEventDone();
        Mouse.legacyBridgeEvent(112, 195, 0, -1, false);
        assertEquals(12, Mouse.getEventDX());
        assertEquals(-5, Mouse.getEventDY());
        assertEquals(-1, Mouse.getEventButton());
        Mouse.legacyBridgeEventDone();
        assertEquals(0, Mouse.getEventDX());
        assertEquals(112, Mouse.getX()); // the pointer stays where it was
    }
}
