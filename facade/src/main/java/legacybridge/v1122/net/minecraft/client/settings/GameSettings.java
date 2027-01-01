package legacybridge.v1122.net.minecraft.client.settings;

public class GameSettings {
    public KeyBinding field_74351_w;
    public KeyBinding field_74314_A;
    public KeyBinding field_74313_G;
    public KeyBinding field_74312_F;
    public KeyBinding field_74368_y;
    public KeyBinding field_74311_E;
    public KeyBinding field_151444_V;
    public KeyBinding field_151445_Q;
    public boolean field_74330_P;
    public int field_74362_aa;
    public String field_74363_ab;
    /** isKeyDown */
    public static boolean func_100015_a(KeyBinding k) { return k != null && k.func_151470_d(); }
    public GameSettings() {}
    /** The client's legacy settings (D20). shortcut: only the language is set (en_us); key bindings and video options come with input and drawing. */
    public static GameSettings legacyBridgeCreate() {
        GameSettings g = new GameSettings();
        g.field_74363_ab = "en_us"; // language
        // the game's own movement and action keys, as legacy code reads them (LWJGL2 default codes)
        g.field_74351_w = KeyBinding.legacyBridgeVanilla("key.forward", 17);
        g.field_74370_x = KeyBinding.legacyBridgeVanilla("key.left", 30);
        g.field_74368_y = KeyBinding.legacyBridgeVanilla("key.back", 31);
        g.field_74366_z = KeyBinding.legacyBridgeVanilla("key.right", 32);
        g.field_74314_A = KeyBinding.legacyBridgeVanilla("key.jump", 57);
        g.field_74311_E = KeyBinding.legacyBridgeVanilla("key.sneak", 42);
        g.field_151444_V = KeyBinding.legacyBridgeVanilla("key.sprint", 29);
        g.field_151445_Q = KeyBinding.legacyBridgeVanilla("key.inventory", 18);
        g.field_74313_G = KeyBinding.legacyBridgeVanilla("key.use", -99);
        g.field_74312_F = KeyBinding.legacyBridgeVanilla("key.attack", -100);
        g.field_74322_I = KeyBinding.legacyBridgeVanilla("key.pickItem", -98);
        return g;
    }
    public boolean field_178879_v;
    public boolean field_82882_x;
    public int field_151442_I;
    public KeyBinding field_74370_x;
    public KeyBinding field_74366_z;
    public KeyBinding field_74322_I;
    public legacybridge.v1122.net.minecraft.util.EnumHandSide field_186715_A;
    public int field_186716_M;
    public boolean field_151455_aw;
    public boolean field_74347_j;
    public int field_74348_k;
    public int field_74320_O;
    public int field_151451_c;
    public boolean field_74336_f;
    public boolean field_74337_g;
    public int field_74350_i;
    public boolean field_74319_N;
    public boolean field_74325_U;
    public int field_74335_Z;
    /** fovSetting, mouseSensitivity. Legacy Mods Compat: backend LegacyHud.renderTick fills them from the real options (fov degrees, sensitivity 0..1) around each RenderTickEvent and applies what mods write; the values here are 1.12.2's defaults until then. */
    public float field_74334_X = 70F, field_74341_c = 0.5F;
    public enum Options {
        INVERT_MOUSE, SENSITIVITY, FOV, GAMMA, SATURATION, RENDER_DISTANCE, VIEW_BOBBING, ANAGLYPH, FRAMERATE_LIMIT, FBO_ENABLE, RENDER_CLOUDS, GRAPHICS, AMBIENT_OCCLUSION, GUI_SCALE, PARTICLES, CHAT_VISIBILITY, CHAT_COLOR, CHAT_LINKS, CHAT_OPACITY, CHAT_LINKS_PROMPT, SNOOPER_ENABLED, USE_FULLSCREEN, ENABLE_VSYNC, USE_VBO, TOUCHSCREEN, CHAT_SCALE, CHAT_WIDTH, CHAT_HEIGHT_FOCUSED, CHAT_HEIGHT_UNFOCUSED, MIPMAP_LEVELS, FORCE_UNICODE_FONT, REDUCED_DEBUG_INFO, ENTITY_SHADOWS, MAIN_HAND, ATTACK_INDICATOR, ENABLE_WEAK_ATTACKS, SHOW_SUBTITLES, REALMS_NOTIFICATIONS, AUTO_JUMP, NARRATOR;
    }
    public void func_74303_b() {
        // saveOptions: the modern game keeps its own
    }
    public boolean field_74358_q;
}
