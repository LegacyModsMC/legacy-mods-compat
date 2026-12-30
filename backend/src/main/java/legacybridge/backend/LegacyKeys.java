package legacybridge.backend;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * Client (D20 input): 1.12.2 key bindings as modern key mappings, so they show in the controls screen and
 * report their key. Registered with the game's RegisterKeyMappingsEvent, or added to the options when a mod
 * registers one later. Codes: legacy LWJGL2 key codes, negative for mouse buttons (-100 + button).
 */
final class LegacyKeys {
    private LegacyKeys() {}

    private static final java.util.List<KeyMapping> PENDING = new java.util.ArrayList<>();
    private static final java.util.Map<String, KeyMapping.Category> CATEGORIES = new java.util.HashMap<>();
    private static boolean registered;

    static synchronized void register(RegisterKeyMappingsEvent e) {
        for (var c : CATEGORIES.values()) e.registerCategory(c);
        for (var k : PENDING) e.register(k);
        LegacyBridgeMod.LOG.info("legacy key bindings: {} registered with the game", PENDING.size());
        PENDING.clear();
        registered = true;
    }

    static InputConstants.Key key(int legacy) {
        if (legacy < 0) return InputConstants.Type.MOUSE.getOrCreate(modernButton(legacy + 100));
        int modern = legacybridge.v1122.org.lwjgl.input.Keyboard.legacyBridgeToModern(legacy);
        return modern < 0 ? InputConstants.UNKNOWN : InputConstants.Type.KEYBOARD.getOrCreate(modern);
    }

    static synchronized Object create(String description, int legacyKeyCode, String category) {
        String path = category == null ? "misc" : category.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
        // shortcut: the controls screen shows the legacy description and category keys untranslated (modern language files don't have them); feed the legacy lang into the modern one when that bothers
        var cat = CATEGORIES.computeIfAbsent(path, p -> new KeyMapping.Category(Identifier.fromNamespaceAndPath("legacybridge", p)));
        var k = new KeyMapping(description, key(legacyKeyCode).getType(), key(legacyKeyCode).getValue(), cat);
        if (!registered) PENDING.add(k);
        else { // late: straight into the options' list, as the event would have
            var o = Minecraft.getInstance().options;
            var all = java.util.Arrays.copyOf(o.keyMappings, o.keyMappings.length + 1);
            all[all.length - 1] = k;
            o.keyMappings = all;
            KeyMapping.resetMapping();
        }
        return k;
    }

    /** The game's own mapping by name, looked up on use (the options may not exist yet when legacy code asks). */
    static KeyMapping resolve(Object handle) {
        if (handle instanceof KeyMapping k) return k;
        if (handle instanceof String name && Minecraft.getInstance() != null && Minecraft.getInstance().options != null)
            for (var k : Minecraft.getInstance().options.keyMappings) if (k.getName().equals(name)) return k;
        return null;
    }

    static boolean down(Object handle) { var k = resolve(handle); return k != null && k.isDown(); }
    static boolean pressed(Object handle) { var k = resolve(handle); return k != null && k.consumeClick(); }

    /** @param unresolved the answer while the game has no options yet (mods ask in preInit): the binding's default key */
    static int code(Object handle, int unresolved) {
        var k = resolve(handle);
        if (k == null) return unresolved;
        var key = k.getKey();
        if (key.getType() == InputConstants.Type.MOUSE) return legacyButton(key.getValue()) - 100;
        return key.getType() == InputConstants.Type.KEYBOARD ? legacybridge.v1122.org.lwjgl.input.Keyboard.legacyBridgeFromModern(key.getValue()) : 0;
    }

    // mouse buttons: LWJGL2 counts 0 left, 1 right, 2 middle, 3.. extra; today's game (SDL) 1 left, 2 middle, 3 right, 4.. extra
    static int modernButton(int legacy) { return legacy == 0 ? InputConstants.MOUSE_BUTTON_LEFT : legacy == 1 ? InputConstants.MOUSE_BUTTON_RIGHT : legacy == 2 ? InputConstants.MOUSE_BUTTON_MIDDLE : legacy + 1; }
    static int legacyButton(int modern) { return modern == InputConstants.MOUSE_BUTTON_LEFT ? 0 : modern == InputConstants.MOUSE_BUTTON_RIGHT ? 1 : modern == InputConstants.MOUSE_BUTTON_MIDDLE ? 2 : modern - 1; }

    static boolean legacyDown(int legacy) {
        var key = key(legacy);
        if (key == InputConstants.UNKNOWN) return false;
        if (key.getType() == InputConstants.Type.KEYBOARD) return InputConstants.isKeyDown(key.getValue());
        var m = Minecraft.getInstance().mouseHandler;
        int b = key.getValue();
        if (b == InputConstants.MOUSE_BUTTON_LEFT ? m.isLeftPressed() : b == InputConstants.MOUSE_BUTTON_RIGHT ? m.isRightPressed() : b == InputConstants.MOUSE_BUTTON_MIDDLE && m.isMiddlePressed()) return true;
        for (var k : Minecraft.getInstance().options.keyMappings) if (k.isDown() && k.getKey().equals(key)) return true; // a held mapping on that button (a press the game made, e.g. the MP test's)
        return false;
    }

    static void set(int legacy, boolean down) { var k = key(legacy); if (k != InputConstants.UNKNOWN) KeyMapping.set(k, down); }

    static String languageCode() { return net.minecraft.client.Minecraft.getInstance().getLanguageManager().getSelected(); }
    static boolean paused() { return net.minecraft.client.Minecraft.getInstance().isPaused(); }
}
