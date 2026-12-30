// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.settings;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GameSettings {
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_74351_w;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_74314_A;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_74313_G;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_74312_F;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_74368_y;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_74311_E;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_151444_V;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_151445_Q;
    public boolean field_74330_P;
    public int field_74362_aa;
    public java.lang.String field_74363_ab;
    /** isKeyDown */
    public static boolean func_100015_a(legacybridge.v1122.net.minecraft.client.settings.KeyBinding k) { return k != null && k.func_151470_d(); }
    public GameSettings() {}
    /** The client's legacy settings (D20). shortcut: only the language is set (en_us); key bindings and video options come with input and drawing. */
    public static GameSettings legacyBridgeCreate() {
        GameSettings g = new GameSettings();
        g.field_74363_ab = "en_us"; // language
        // the game's own movement and action keys, as legacy code reads them (LWJGL2 default codes)
        g.field_74351_w = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.forward", 17);
        g.field_74370_x = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.left", 30);
        g.field_74368_y = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.back", 31);
        g.field_74366_z = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.right", 32);
        g.field_74314_A = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.jump", 57);
        g.field_74311_E = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.sneak", 42);
        g.field_151444_V = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.sprint", 29);
        g.field_151445_Q = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.inventory", 18);
        g.field_74313_G = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.use", -99);
        g.field_74312_F = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.attack", -100);
        g.field_74322_I = legacybridge.v1122.net.minecraft.client.settings.KeyBinding.legacyBridgeVanilla("key.pickItem", -98);
        return g;
    }
    // ---- added by tools/stubgen --merge
    public boolean field_178879_v;
    public boolean field_82882_x;
    public int field_151442_I;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_74370_x;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_74366_z;
    public legacybridge.v1122.net.minecraft.client.settings.KeyBinding field_74322_I;
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.EnumHandSide field_186715_A;
    public int field_186716_M;
    public boolean field_151455_aw;
    // ---- added by tools/stubgen --merge
    public boolean field_74347_j;
    // ---- added by tools/stubgen --merge
    public int field_74348_k;
    public int field_74320_O;
    // ---- added by tools/stubgen --merge
    public int field_151451_c;
    public boolean field_74336_f;
    public boolean field_74337_g;
    public int field_74350_i;
    public boolean field_74319_N;
    public boolean field_74325_U;
    public int field_74335_Z;
    public static java.lang.String func_74298_c(int p0) {
        legacybridge.facade.Stub.hit("GameSettings.func_74298_c(I)Ljava/lang/String;");
        return null;
    }
    /** fovSetting, mouseSensitivity. Legacy Mods Compat: backend LegacyHud.renderTick fills them from the real options (fov degrees, sensitivity 0..1) around each RenderTickEvent and applies what mods write; the values here are 1.12.2's defaults until then. */
    public float field_74334_X = 70F, field_74341_c = 0.5F;
    // ---- added by tools/stubgen --merge
    public boolean func_74308_b(legacybridge.v1122.net.minecraft.client.settings.GameSettings.Options p0) {
        legacybridge.facade.Stub.hit("GameSettings.func_74308_b(Lnet/minecraft/client/settings/GameSettings$Options;)Z");
        return false;
    }
    public enum Options {
        INVERT_MOUSE, SENSITIVITY, FOV, GAMMA, SATURATION, RENDER_DISTANCE, VIEW_BOBBING, ANAGLYPH, FRAMERATE_LIMIT, FBO_ENABLE, RENDER_CLOUDS, GRAPHICS, AMBIENT_OCCLUSION, GUI_SCALE, PARTICLES, CHAT_VISIBILITY, CHAT_COLOR, CHAT_LINKS, CHAT_OPACITY, CHAT_LINKS_PROMPT, SNOOPER_ENABLED, USE_FULLSCREEN, ENABLE_VSYNC, USE_VBO, TOUCHSCREEN, CHAT_SCALE, CHAT_WIDTH, CHAT_HEIGHT_FOCUSED, CHAT_HEIGHT_UNFOCUSED, MIPMAP_LEVELS, FORCE_UNICODE_FONT, REDUCED_DEBUG_INFO, ENTITY_SHADOWS, MAIN_HAND, ATTACK_INDICATOR, ENABLE_WEAK_ATTACKS, SHOW_SUBTITLES, REALMS_NOTIFICATIONS, AUTO_JUMP, NARRATOR;
    }
    // ---- added by tools/stubgen --merge
    public void func_74303_b() {
        // saveOptions: the modern game keeps its own
    }
    // ---- added by tools/stubgen --merge
    public boolean field_74358_q;
    public float func_186711_a(legacybridge.v1122.net.minecraft.util.SoundCategory p0) {
        legacybridge.facade.Stub.hit("GameSettings.func_186711_a(Lnet/minecraft/util/SoundCategory;)F");
        return 0F;
    }
}
