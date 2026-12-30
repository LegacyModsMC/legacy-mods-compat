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
    // the event a legacy window is handling now (handleMouseInput), in LWJGL2 terms: window pixels from the bottom left, wheel 120 per notch,
    // button -1 for the wheel and for a drag; and where the pointer is
    private static int eventX, eventY, eventDWheel, eventDX, eventDY, eventButton = -1, lastX, lastY, pointerX, pointerY;
    private static boolean eventState;
    public static void legacyBridgeEvent(int x, int y, int dWheel, int button, boolean down) {
        eventDX = down ? 0 : x - lastX; eventDY = down ? 0 : y - lastY; // since the last event; none on a press
        eventX = lastX = pointerX = x; eventY = lastY = pointerY = y; eventDWheel = dWheel; eventButton = button; eventState = down; wheel += dWheel;
    }
    public static void legacyBridgeEventDone() { eventX = eventY = eventDWheel = eventDX = eventDY = 0; eventButton = -1; eventState = false; }
    public static void legacyBridgePointer(int x, int y) { pointerX = x; pointerY = y; }
    private static int wheel;
    protected Mouse() {}
    // ---- added by tools/stubgen --merge
    public static int getX() { return pointerX; }
    public static int getY() { return pointerY; }
    // ---- added by tools/stubgen --merge
    /** isButtonDown: is that mouse button (0 left, 1 right, 2 middle) held now; legacy key codes give buttons as -100 + button */
    public static boolean isButtonDown(int button) { return legacybridge.facade.backend.Backend.Holder.get().legacyKeyDown(button - 100); }
    /** getDWheel: the wheel turned since the last call (the Thaumonomicon zooms its map with it in drawScreen) */
    public static int getDWheel() { int w = wheel; wheel = 0; return w; }
    // ---- added by tools/stubgen --merge
    public static int getEventButton() { return eventButton; }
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
    public static boolean getEventButtonState() { return eventState; }
    /** How far the pointer moved for this event (a mod's 3D view turns by it). shortcut: moves with no button held aren't sent; add when a window follows the pointer */
    public static int getEventDX() { return eventDX; }
    public static int getEventDY() { return eventDY; }
}
