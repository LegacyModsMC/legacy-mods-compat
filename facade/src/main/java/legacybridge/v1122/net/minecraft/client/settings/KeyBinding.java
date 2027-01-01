package legacybridge.v1122.net.minecraft.client.settings;

import legacybridge.facade.backend.Backend;

public class KeyBinding implements Comparable<KeyBinding> {
    private final String field_74515_c;   // keyDescription
    private int field_151472_e;     // keyCodeDefault
    private final String field_151471_f;  // keyCategory
    /** The modern key mapping behind it (null until registered, or on a server). */
    public Object legacyBridgeHandle;

    public KeyBinding(String description, int keyCode, String category) {
        field_74515_c = description; field_151472_e = keyCode; field_151471_f = category;
    }
    /** A binding standing for the game's own mapping (GameSettings' movement and use keys). */
    public static KeyBinding legacyBridgeVanilla(String name, int keyCode) {
        var k = new KeyBinding(name, keyCode, "key.categories.legacybridge");
        k.legacyBridgeHandle = Backend.Holder.get().vanillaKey(name);
        return k;
    }
    /** isKeyDown */
    public boolean func_151470_d() { return legacyBridgeHandle != null && Backend.Holder.get().keyDown(legacyBridgeHandle); }
    /** isPressed: one press is reported once */
    public boolean func_151468_f() { return legacyBridgeHandle != null && Backend.Holder.get().keyPressed(legacyBridgeHandle); }
    /** getKeyDescription */
    public String func_151464_g() { return field_74515_c; }
    /** getKeyCategory */
    public String func_151466_e() { return field_151471_f; }
    /** getKeyCodeDefault */
    public int func_151469_h() { return field_151472_e; }
    public int compareTo(KeyBinding p0) { return field_151471_f.equals(p0.field_151471_f) ? field_74515_c.compareTo(p0.field_74515_c) : field_151471_f.compareTo(p0.field_151471_f); }
    /** isActiveAndMatches (Forge): bound to that key */
    public boolean isActiveAndMatches(int key) { return key != 0 && key == func_151463_i(); }
    /** getDisplayName: the name of the key it is bound to ("X"). shortcut: the description when unbound, a mouse button or on a server. */
    public String getDisplayName() {
        int code = func_151463_i();
        String name = code > 0 ? legacybridge.v1122.org.lwjgl.input.Keyboard.getKeyName(code) : null;
        return name != null ? name : field_74515_c;
    }
    protected KeyBinding() { this("", 0, ""); }
    /** setKeyCode. shortcut: a key the game lists in its controls keeps the player's choice */
    public void func_151462_b(int p0) { field_151472_e = p0; }
    /** getKeyCode: the key it is bound to now */
    public int func_151463_i() { return legacyBridgeHandle == null ? field_151472_e : Backend.Holder.get().keyCode(legacyBridgeHandle, field_151472_e); }
    /** Forge's (description, conflict context, key, category); shortcut: the context is ignored */
    public KeyBinding(String p0, legacybridge.v1122.net.minecraftforge.client.settings.IKeyConflictContext p1, int p2, String p3) { this(p0, p2, p3); }
    /** setKeyBindState */
    public static void func_74510_a(int p0, boolean p1) { Backend.Holder.get().setKeyDown(p0, p1); }
}
