package legacybridge.facade;

import legacybridge.v1122.net.minecraft.client.gui.GuiScreen;
import legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer;
import legacybridge.v1122.org.lwjgl.input.Keyboard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HandleKeyboardInputTest {
    @Test void aWindowSeesTheKeyEventThenTypesIt() throws Exception {
        var seen = new StringBuilder();
        var screen = new GuiScreen() {
            @Override public void func_146282_l() throws java.io.IOException {
                if (Keyboard.getEventKeyState() && Keyboard.getEventKey() == 28) seen.append("done");
                super.func_146282_l();
            }
            @Override protected void func_73869_a(char c, int key) { seen.append('[').append(c == 0 ? "" : c).append(key).append(']'); }
        };
        screen.legacyBridgeKey('a', 30);
        screen.legacyBridgeKey((char) 0, 28);
        assertEquals("[a30]done[28]", seen.toString());
    }

    @Test void aContainerWindowStillTellsWhetherItUsedTheKey() throws Exception {
        assertFalse(new GuiContainer(null) { }.legacyBridgeKeyTyped('e', 18));
        assertTrue(new GuiContainer(null) { @Override protected void func_73869_a(char c, int key) { } }.legacyBridgeKeyTyped('e', 18));
        assertTrue(new GuiContainer(null) { @Override public void func_146282_l() { } }.legacyBridgeKeyTyped('e', 18), "eaten before keyTyped");
    }
}
