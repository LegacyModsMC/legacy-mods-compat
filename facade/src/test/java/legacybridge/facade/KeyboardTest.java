package legacybridge.facade;

import legacybridge.v1122.org.lwjgl.input.Keyboard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KeyboardTest {
    @Test
    void modernKeysBecomeLwjgl2Codes() { // modern codes: InputConstants.KEY_* of 26.3
        assertEquals(1, Keyboard.legacyBridgeFromModern(41));    // Escape
        assertEquals(30, Keyboard.legacyBridgeFromModern(4));    // A
        assertEquals(18, Keyboard.legacyBridgeFromModern(8));    // E
        assertEquals(44, Keyboard.legacyBridgeFromModern(29));   // Z
        assertEquals(2, Keyboard.legacyBridgeFromModern(30));    // 1
        assertEquals(11, Keyboard.legacyBridgeFromModern(39));   // 0
        assertEquals(28, Keyboard.legacyBridgeFromModern(40));   // Enter
        assertEquals(14, Keyboard.legacyBridgeFromModern(42));   // Backspace
        assertEquals(15, Keyboard.legacyBridgeFromModern(43));   // Tab
        assertEquals(57, Keyboard.legacyBridgeFromModern(44));   // Space
        assertEquals(59, Keyboard.legacyBridgeFromModern(58));   // F1
        assertEquals(68, Keyboard.legacyBridgeFromModern(67));   // F10
        assertEquals(87, Keyboard.legacyBridgeFromModern(68));   // F11
        assertEquals(203, Keyboard.legacyBridgeFromModern(80));  // Left
        assertEquals(82, Keyboard.legacyBridgeFromModern(98));   // keypad 0
        assertEquals(221, Keyboard.legacyBridgeFromModern(101)); // Menu
        assertEquals(29, Keyboard.legacyBridgeFromModern(224));  // left Ctrl
        assertEquals(42, Keyboard.legacyBridgeFromModern(225));  // left Shift
        assertEquals(0, Keyboard.legacyBridgeFromModern(999));
    }
}
