// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.org.lwjgl.input;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Mouse {
    public static int getEventX() { return eventX; }
    public static int getEventY() { return eventY; }
    public static int getEventDWheel() { return eventDWheel; }
    /** shortcut: ignored; today's game grabs and frees the mouse as windows open and close. Grab it if a mod needs mouse look in its own screen. */
    public static void setGrabbed(boolean grab) {}
    // the event a legacy window is handling now (handleMouseInput), in LWJGL2 terms: window pixels from the bottom left, wheel 120 per notch
    private static int eventX, eventY, eventDWheel;
    public static void legacyBridgeEvent(int x, int y, int dWheel) { eventX = x; eventY = y; eventDWheel = dWheel; wheel += dWheel; }
    private static int wheel;
    protected Mouse() {}
    // ---- added by tools/stubgen --merge
    public static int getX() {
        legacybridge.facade.Stub.hit("Mouse.getX()I");
        return 0;
    }
    public static int getY() {
        legacybridge.facade.Stub.hit("Mouse.getY()I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    /** isButtonDown: is that mouse button (0 left, 1 right, 2 middle) held now; legacy key codes give buttons as -100 + button */
    public static boolean isButtonDown(int button) { return legacybridge.facade.backend.Backend.Holder.get().legacyKeyDown(button - 100); }
    /** getDWheel: the wheel turned since the last call (the Thaumonomicon zooms its map with it in drawScreen) */
    public static int getDWheel() { int w = wheel; wheel = 0; return w; }
    // ---- added by tools/stubgen --merge
    public static int getEventButton() {
        legacybridge.facade.Stub.hit("Mouse.getEventButton()I");
        return 0;
    }
    public static boolean isGrabbed() {
        legacybridge.facade.Stub.hit("Mouse.isGrabbed()Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public static boolean isInsideWindow() {
        legacybridge.facade.Stub.hit("Mouse.isInsideWindow()Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.org.lwjgl.input.Cursor setNativeCursor(legacybridge.v1122.org.lwjgl.input.Cursor p0) {
        legacybridge.facade.Stub.hit("Mouse.setNativeCursor(Lorg/lwjgl/input/Cursor;)Lorg/lwjgl/input/Cursor;");
        return null;
    }
    public static boolean isCreated() {
        return true;
    }
    public static boolean next() {
        legacybridge.facade.Stub.hit("Mouse.next()Z");
        return false;
    }
    public static boolean getEventButtonState() {
        legacybridge.facade.Stub.hit("Mouse.getEventButtonState()Z");
        return false;
    }
}
