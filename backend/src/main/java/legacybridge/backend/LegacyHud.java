package legacybridge.backend;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import legacybridge.v1122.net.minecraftforge.client.event.RenderGameOverlayEvent;
import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;

/**
 * Client: Forge 1.12.2's RenderGameOverlayEvent, once per frame from one GUI layer above the game's own HUD. Pre ALL, Pre and Post of the
 * elements mods listen for (the game draws its own, so a mod that cancels a Pre cannot remove it), the Text event with its left and right
 * lines (ProjectEX's EMC lines, BuildCraft's) drawn as 1.12.2 did, then Post ALL. The mods draw through LegacyGuiDraw, as in a legacy window.
 * HEALTH is left out: its one listener, Mantle, draws the heart row in place of the game's, which is still there, from icons.png and
 * GuiIngameForge.left_height, which are not: a plain bar that climbed the screen. shortcut: past 20 health the game's rows show, not Mantle's coloured ones.
 * shortcut: every element's Pre/Post come together here (a mod drawing in Pre CROSSHAIRS draws over the game's hotbar, not under it).
 */
final class LegacyHud {
    private static final LegacyGuiDraw DRAW = new LegacyGuiDraw();
    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final String[] ELEMENTS = {"HELMET", "PORTAL", "CROSSHAIRS", "BOSSHEALTH", "ARMOR", "FOOD", "AIR", "HOTBAR", "EXPERIENCE", "HEALTHMOUNT", "JUMPBAR", "POTION_ICONS"};

    static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        DRAW.g = g;
        NeoForgeBackend.guiDraw = DRAW;
        try {
            var type = RenderGameOverlayEvent.ElementType.class;
            float pt = delta.getGameTimeDeltaPartialTick(false);
            var res = new legacybridge.v1122.net.minecraft.client.gui.ScaledResolution(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x());
            ForgeHooks.legacyBridgePost(new RenderGameOverlayEvent.Pre(pt, res, Enum.valueOf(type, "ALL")));
            for (String name : ELEMENTS) {
                var t = Enum.valueOf(type, name);
                ForgeHooks.legacyBridgePost(new RenderGameOverlayEvent.Pre(pt, res, t));
                ForgeHooks.legacyBridgePost(new RenderGameOverlayEvent.Post(pt, res, t));
            }
            var left = new java.util.ArrayList<String>(); var right = new java.util.ArrayList<String>();
            var text = new RenderGameOverlayEvent.Text(pt, res, left, right);
            ForgeHooks.legacyBridgePost(text);
            if (!text.isCanceled()) { // GuiIngameForge.renderHUDText: a shaded line each, left from the corner, right from the other
                int top = 2;
                for (String s : left) { lines(g, mc, s, 2, top); top += 9; }
                top = 2;
                for (String s : right) { lines(g, mc, s, res.func_78326_a() - 2 - mc.font.width(s), top); top += 9; }
            }
            ForgeHooks.legacyBridgePost(new RenderGameOverlayEvent.Post(pt, res, Enum.valueOf(type, "TEXT")));
            ForgeHooks.legacyBridgePost(new RenderGameOverlayEvent.Post(pt, res, Enum.valueOf(type, "ALL")));
            try { legacybridge.v1122.net.minecraft.client.gui.toasts.GuiToast.LEGACY_BRIDGE.legacyBridgeDraw(res.func_78326_a(), System.currentTimeMillis()); }
            catch (RuntimeException | LinkageError t) { if (FAILED.add("toast")) LegacyBridgeMod.LOG.error("legacy toast failed (logged once)", t); }
            renderTick(false, delta); // END here: GUI drawing works in this layer
        } finally {
            DRAW.endScissors();
            DRAW.g = null;
            if (NeoForgeBackend.guiDraw == DRAW) NeoForgeBackend.guiDraw = null;
        }
    }

    private static final net.minecraft.resources.Identifier SPECIAL_ARMOUR = net.minecraft.resources.Identifier.fromNamespaceAndPath("legacybridge", "special_armour_bar");
    /** The armour points the bar last showed (multiplayer.sh reads it). */
    static int armourShown;

    /** The game's armour bar with special armour's points in it. They are on the player only while the bar is drawn: LegacyArmor decides what this armour takes away. */
    static net.neoforged.neoforge.client.gui.GuiLayer armourBar(net.neoforged.neoforge.client.gui.GuiLayer bar) {
        return (g, delta) -> {
            var armour = Minecraft.getInstance().getCameraEntity() instanceof net.minecraft.world.entity.player.Player p ? p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) : null;
            int extra = armour == null ? 0 : LegacyArmor.display((net.minecraft.world.entity.player.Player) Minecraft.getInstance().getCameraEntity());
            try {
                if (extra > 0) armour.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(SPECIAL_ARMOUR, extra, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
                armourShown = armour == null ? 0 : (int) armour.getValue();
                bar.render(g, delta);
            } finally { if (extra > 0) armour.removeModifier(SPECIAL_ARMOUR); }
        };
    }

    static float fovOverride; // degrees a legacy mod wrote to GameSettings.fovSetting (Portal Gun's zoom), 0 = none
    private static float fovReal;

    /**
     * Forge 1.12.2's RenderTickEvent: START from the frame's first field-of-view question (frameStart), END from the GUI layer (LegacyHud.render). GameSettings.fovSetting and
     * mouseSensitivity read the real options before the listeners run; what they write after is applied. The fov goes through
     * ViewportEvent.ComputeFov (Portal Gun zooms to ~7 degrees, below the options slider's 30), the mouse sensitivity into the option.
     * shortcut: both phases only while a world is open (1.12.2 also posted on the title screen).
     */
    static void renderTick(boolean start, DeltaTracker delta) {
        legacybridge.v1122.net.minecraftforge.client.model.animation.Animation.setClientPartialTickTime(delta.getGameTimeDeltaPartialTick(false));
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) { fovOverride = 0; return; }
        var gs = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71474_y;
        if (gs == null) return;
        fovReal = mc.options.fov().get();
        float mouse = mc.options.sensitivity().get().floatValue();
        gs.field_74334_X = fovOverride > 0 ? fovOverride : fovReal;
        gs.field_74341_c = mouse;
        var phase = start ? TickEvent.Phase.START : TickEvent.Phase.END;
        ForgeHooks.legacyBridgePost(new TickEvent.RenderTickEvent(phase, delta.getGameTimeDeltaPartialTick(false)));
        fovOverride = Math.abs(gs.field_74334_X - fovReal) < 0.01f ? 0 : gs.field_74334_X;
        if (Math.abs(gs.field_74341_c - mouse) > 1e-4f) mc.options.sensitivity().set((double) Math.max(0f, Math.min(1f, gs.field_74341_c)));
    }

    private static boolean started;

    /**
     * Once a frame, before anything is prepared for drawing: RenderFrameEvent.Pre comes after that today, so mods drew with the last frame's
     * partial tick (CodeChickenLib's clock jumped ahead and back at every tick: twitching ChickenChunks lasers). It stays the fallback.
     */
    static void frameStart(DeltaTracker delta) {
        if (started) return;
        started = true;
        renderTick(true, delta);
    }
    static void frameEnd() { started = false; }

    static void computeFov(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov e) {
        frameStart(Minecraft.getInstance().getDeltaTracker());
        if (fovOverride > 0 && fovReal > 0) e.setFOV(e.getFOV() * fovOverride / fovReal); // keeps the sprint/effects scaling
    }

    /** Forge 1.12.2's FOVUpdateEvent. The mods' change is scaled by the player's "FOV effects" option, as the game scales its own. */
    static void fov(net.neoforged.neoforge.client.event.ComputeFovModifierEvent e) {
        var legacy = new legacybridge.v1122.net.minecraftforge.client.event.FOVUpdateEvent(LegacyMenus.player(e.getPlayer()), e.getFovModifier());
        ForgeHooks.legacyBridgePost(legacy);
        if (legacy.getNewfov() != legacy.getFov()) e.setNewFovModifier(e.getNewFovModifier() + (legacy.getNewfov() - legacy.getFov()) * e.getFovScale());
    }

    private static void lines(GuiGraphicsExtractor g, Minecraft mc, String s, int x, int y) {
        if (s == null || s.isEmpty()) return;
        g.fill(x - 1, y - 1, x + mc.font.width(s) + 1, y + 8, 0x90505050);
        g.text(mc.font, s, x, y, 0xFFE0E0E0, false);
    }
}
