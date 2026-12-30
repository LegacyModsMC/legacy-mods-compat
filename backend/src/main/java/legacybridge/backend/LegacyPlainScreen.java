package legacybridge.backend;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Client only: a 1.12.2 screen with no item slots (Thaumcraft's Thaumonomicon), shown by the mod's own displayGuiScreen
 * or client-side openGui. The legacy screen draws itself and takes the mouse, wheel and keys. LegacyScreen is the one with slots.
 */
final class LegacyPlainScreen extends Screen {
    private legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui;
    private final LegacyGuiDraw draw = new LegacyGuiDraw();
    private long clickedAt;
    private net.minecraft.client.input.KeyEvent pendingKey;

    private LegacyPlainScreen(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui) {
        super(Component.empty());
        this.gui = gui;
    }

    legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui() { return gui; }

    static void show(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui) {
        var mc = Minecraft.getInstance();
        mc.execute(() -> mc.gui.setScreen(new LegacyPlainScreen(gui)));
    }

    private void legacy(String what, Runnable r) {
        if (gui == null) return;
        var before = NeoForgeBackend.guiDraw;
        NeoForgeBackend.guiDraw = draw;
        try {
            r.run();
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy screen {} failed in {}; closing it", gui.getClass().getName(), what, e);
            gui = null;
            onClose();
        } finally {
            legacybridge.facade.client.LegacyWorldRender.endView();
            draw.endScissors();
            NeoForgeBackend.guiDraw = before;
        }
    }

    @Override protected void init() {
        var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        mc.field_71462_r = gui;
        if (mc.field_71439_g != null) LegacyMenus.syncInventory(Minecraft.getInstance().player, mc.field_71439_g); // a screen may count the whole bag (the Aether's Queen: ten medals)
        legacy("init", () -> gui.func_146280_a(mc, width, height));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractRenderState(g, mouseX, mouseY, a);
        draw.g = g;
        LegacyScreen.pointer(mouseX, mouseY, width, height);
        legacy("draw", () -> gui.func_73863_a(mouseX, mouseY, a));
        draw.g = null;
    }

    @Override public void tick() { legacy("tick", () -> gui.func_73876_c()); }

    @Override public boolean isPauseScreen() { return false; } // the mod's screens talk to the server while open

    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent e, boolean doubleClick) {
        clickedAt = System.currentTimeMillis();
        legacy("mouse click", () -> {
            try { gui.legacyBridgeMouseClicked((int) e.x(), (int) e.y(), LegacyKeys.legacyButton(e.button())); }
            catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
            LegacyScreen.mouseInput(gui, e.x(), e.y(), width, height, 0, LegacyKeys.legacyButton(e.button()), true);
        });
        return true;
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e) {
        legacy("mouse release", () -> {
            gui.legacyBridgeMouseReleased((int) e.x(), (int) e.y(), LegacyKeys.legacyButton(e.button()));
            LegacyScreen.mouseInput(gui, e.x(), e.y(), width, height, 0, LegacyKeys.legacyButton(e.button()), false);
        });
        return true;
    }

    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent e, double dx, double dy) {
        legacy("mouse drag", () -> {
            gui.legacyBridgeMouseDragged((int) e.x(), (int) e.y(), LegacyKeys.legacyButton(e.button()), System.currentTimeMillis() - clickedAt);
            LegacyScreen.mouseInput(gui, e.x(), e.y(), width, height, 0, -1, false);
        });
        return true;
    }

    @Override public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        legacy("mouse wheel", () -> LegacyScreen.mouseInput(gui, x, y, width, height, (int) (scrollY * 120), -1, false));
        return true;
    }

    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent e) {
        int k = e.key(); // as LegacyScreen: keys that type are sent with their character
        boolean inventory = minecraft.options.keyInventory.matches(e);
        if (!inventory && ((k >= 4 && k <= 39) || (k >= 44 && k <= 56)) && !e.hasControlDown()) { pendingKey = e; return true; }
        pendingKey = null;
        legacyKey(inventory && k >= 4 && k <= 29 ? (char) ((e.hasShiftDown() ? 'A' : 'a') + k - 4) : 0, e);
        // Escape closes, unless the screen went somewhere else itself (a research page goes back to the book)
        if (e.isEscape() && minecraft.gui.screen() == this) onClose();
        return true;
    }

    @Override public boolean charTyped(net.minecraft.client.input.CharacterEvent e) {
        var key = pendingKey;
        pendingKey = null;
        if (key != null) legacyKey((char) e.codepoint(), key);
        return true;
    }

    private void legacyKey(char c, net.minecraft.client.input.KeyEvent e) {
        legacy("key", () -> {
            try { gui.legacyBridgeKey(c, legacybridge.v1122.org.lwjgl.input.Keyboard.legacyBridgeFromModern(e.key())); }
            catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
        });
    }

    @Override public void removed() {
        legacy("close", () -> gui.func_146281_b());
        var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        if (mc.field_71462_r == gui) mc.field_71462_r = null;
        super.removed();
    }

    /** Test aid: the mod's screen class. */
    String legacyGuiName() { return gui == null ? null : gui.getClass().getName(); }
}
