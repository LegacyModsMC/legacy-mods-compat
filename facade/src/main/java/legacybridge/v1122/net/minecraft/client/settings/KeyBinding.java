// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.settings;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class KeyBinding implements java.lang.Comparable<legacybridge.v1122.net.minecraft.client.settings.KeyBinding> {
    private final String field_74515_c;   // keyDescription
    private int field_151472_e;     // keyCodeDefault
    private final String field_151471_f;  // keyCategory
    /** The modern key mapping behind it (null until registered, or on a server). */
    public Object legacyBridgeHandle;

    public KeyBinding(java.lang.String description, int keyCode, java.lang.String category) {
        field_74515_c = description; field_151472_e = keyCode; field_151471_f = category;
    }
    /** A binding standing for the game's own mapping (GameSettings' movement and use keys). */
    public static KeyBinding legacyBridgeVanilla(String name, int keyCode) {
        var k = new KeyBinding(name, keyCode, "key.categories.legacybridge");
        k.legacyBridgeHandle = legacybridge.facade.backend.Backend.Holder.get().vanillaKey(name);
        return k;
    }
    /** isKeyDown */
    public boolean func_151470_d() { return legacyBridgeHandle != null && legacybridge.facade.backend.Backend.Holder.get().keyDown(legacyBridgeHandle); }
    /** isPressed: one press is reported once */
    public boolean func_151468_f() { return legacyBridgeHandle != null && legacybridge.facade.backend.Backend.Holder.get().keyPressed(legacyBridgeHandle); }
    /** getKeyDescription */
    public java.lang.String func_151464_g() { return field_74515_c; }
    /** getKeyCategory */
    public java.lang.String func_151466_e() { return field_151471_f; }
    /** getKeyCodeDefault */
    public int func_151469_h() { return field_151472_e; }
    public int compareTo(legacybridge.v1122.net.minecraft.client.settings.KeyBinding p0) { return field_151471_f.equals(p0.field_151471_f) ? field_74515_c.compareTo(p0.field_74515_c) : field_151471_f.compareTo(p0.field_151471_f); }
    /** isActiveAndMatches (Forge): bound to that key */
    public boolean isActiveAndMatches(int key) { return key != 0 && key == func_151463_i(); }
    public void setKeyConflictContext(legacybridge.v1122.net.minecraftforge.client.settings.IKeyConflictContext p0) {
        legacybridge.facade.Stub.hit("KeyBinding.setKeyConflictContext(Lnet/minecraftforge/client/settings/IKeyConflictContext;)V");
    }
    public legacybridge.v1122.net.minecraftforge.client.settings.IKeyConflictContext getKeyConflictContext() {
        legacybridge.facade.Stub.hit("KeyBinding.getKeyConflictContext()Lnet/minecraftforge/client/settings/IKeyConflictContext;");
        return null;
    }
    public legacybridge.v1122.net.minecraftforge.client.settings.KeyModifier getKeyModifierDefault() {
        legacybridge.facade.Stub.hit("KeyBinding.getKeyModifierDefault()Lnet/minecraftforge/client/settings/KeyModifier;");
        return null;
    }
    public legacybridge.v1122.net.minecraftforge.client.settings.KeyModifier getKeyModifier() {
        legacybridge.facade.Stub.hit("KeyBinding.getKeyModifier()Lnet/minecraftforge/client/settings/KeyModifier;");
        return null;
    }
    public void setKeyModifierAndCode(legacybridge.v1122.net.minecraftforge.client.settings.KeyModifier p0, int p1) {
        legacybridge.facade.Stub.hit("KeyBinding.setKeyModifierAndCode(Lnet/minecraftforge/client/settings/KeyModifier;I)V");
    }
    public void setToDefault() {
        legacybridge.facade.Stub.hit("KeyBinding.setToDefault()V");
    }
    public boolean isSetToDefaultValue() {
        legacybridge.facade.Stub.hit("KeyBinding.isSetToDefaultValue()Z");
        return false;
    }
    public boolean conflicts(legacybridge.v1122.net.minecraft.client.settings.KeyBinding p0) {
        legacybridge.facade.Stub.hit("KeyBinding.conflicts(Lnet/minecraft/client/settings/KeyBinding;)Z");
        return false;
    }
    public boolean hasKeyCodeModifierConflict(legacybridge.v1122.net.minecraft.client.settings.KeyBinding p0) {
        legacybridge.facade.Stub.hit("KeyBinding.hasKeyCodeModifierConflict(Lnet/minecraft/client/settings/KeyBinding;)Z");
        return false;
    }
    /** getDisplayName: the name of the key it is bound to ("X"). shortcut: the description when unbound, a mouse button or on a server. */
    public java.lang.String getDisplayName() {
        int code = func_151463_i();
        String name = code > 0 ? legacybridge.v1122.org.lwjgl.input.Keyboard.getKeyName(code) : null;
        return name != null ? name : field_74515_c;
    }
    protected KeyBinding() { this("", 0, ""); }
    // ---- added by tools/stubgen --merge
    /** setKeyCode. shortcut: a key the game lists in its controls keeps the player's choice */
    public void func_151462_b(int p0) { field_151472_e = p0; }
    /** getKeyCode: the key it is bound to now */
    public int func_151463_i() { return legacyBridgeHandle == null ? field_151472_e : legacybridge.facade.backend.Backend.Holder.get().keyCode(legacyBridgeHandle, field_151472_e); }
    // ---- added by tools/stubgen --merge
    /** Forge's (description, conflict context, key, category); shortcut: the context is ignored */
    public KeyBinding(java.lang.String p0, legacybridge.v1122.net.minecraftforge.client.settings.IKeyConflictContext p1, int p2, java.lang.String p3) { this(p0, p2, p3); }
    // ---- added by tools/stubgen --merge
    /** setKeyBindState */
    public static void func_74510_a(int p0, boolean p1) { legacybridge.facade.backend.Backend.Holder.get().setKeyDown(p0, p1); }
}
