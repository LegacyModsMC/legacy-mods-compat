// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.org.lwjgl.input;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Keyboard {
    /**
     * The LWJGL2 key code 1.12.2 mods compare against (Keyboard.KEY_*) for a modern key code, or 0 (KEY_NONE).
     * Minecraft 26.3's key codes (InputConstants.KEY_*) are USB HID usage numbers (SDL scancodes), not GLFW's.
     */
    public static int legacyBridgeFromModern(int key) {
        if (key >= 4 && key < 4 + CODES.length) return CODES[key - 4];
        if (key >= 224 && key < 224 + MODIFIERS.length) return MODIFIERS[key - 224];
        return 0;
    }
    private static final int[] CODES = { // from HID 4 (A)
        30, 48, 46, 32, 18, 33, 34, 35, 23, 36, 37, 38, 50, 49, 24, 25, 16, 19, 31, 20, 22, 47, 17, 45, 21, 44, // A..Z
        2, 3, 4, 5, 6, 7, 8, 9, 10, 11, // 1..9, 0
        28, 1, 14, 15, 57, 12, 13, 26, 27, 43, 0, 39, 40, 41, 51, 52, 53, 58, // Enter Esc Backspace Tab Space - = [ ] \ (#) ; ' ` , . / CapsLock
        59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 87, 88, // F1..F12
        183, 70, 197, 210, 199, 201, 211, 207, 209, 205, 203, 208, 200, // PrintScreen ScrollLock Pause Insert Home PageUp Delete End PageDown Right Left Down Up
        69, 181, 55, 74, 78, 156, 79, 80, 81, 75, 76, 77, 71, 72, 73, 82, 83, 0, 221}; // NumLock, keypad / * - + Enter 1..9 0 ., (\), Menu
    private static final int[] MODIFIERS = {29, 42, 56, 219, 157, 54, 184, 220}; // left Ctrl Shift Alt Super, right the same

    /** isKeyDown: is that key held now */
    public static boolean isKeyDown(int key) { return legacybridge.facade.backend.Backend.Holder.get().legacyKeyDown(key); }
    /** The modern key code (InputConstants.KEY_*) for an LWJGL2 one, or -1. */
    public static int legacyBridgeToModern(int legacy) {
        if (legacy <= 0) return -1;
        for (int k = 0; k < 300; k++) if (legacyBridgeFromModern(k) == legacy) return k;
        return -1;
    }
    public static void enableRepeatEvents(boolean p0) {
        legacybridge.facade.Stub.hit("Keyboard.enableRepeatEvents(Z)V");
    }
    protected Keyboard() {}
    // ---- added by tools/stubgen --merge
    /** The name of an LWJGL2 key code as the game shows it ("X", "Left Shift"); LWJGL2 itself said "LSHIFT". shortcut: null for a code with no key, and on a server. */
    public static java.lang.String getKeyName(int p0) { return legacybridge.facade.backend.Backend.Holder.get().legacyKeyName(p0); }
    /** LWJGL2 had 256 key codes (0-255). */
    public static int getKeyCount() { return 256; }
    // ---- added by tools/stubgen --merge
    private static int eventKey;
    private static boolean eventState;
    public static int getEventKey() { return eventKey; }
    public static boolean getEventKeyState() { return eventState; }
    /** The key event a window is being told about (GuiScreenEvent.KeyboardInputEvent). */
    public static void legacyBridgeEvent(int key, boolean down) { eventKey = key; eventState = down; }
    // ---- added by tools/stubgen --merge
    public static boolean isCreated() {
        return true;
    }
    public static int getKeyIndex(java.lang.String p0) {
        legacybridge.facade.Stub.hit("Keyboard.getKeyIndex(Ljava/lang/String;)I");
        return 0;
    }
    public static boolean next() {
        legacybridge.facade.Stub.hit("Keyboard.next()Z");
        return false;
    }
    public static char getEventCharacter() { return legacybridge.v1122.net.minecraft.client.gui.GuiScreen.legacyBridgeTyped; }
}
