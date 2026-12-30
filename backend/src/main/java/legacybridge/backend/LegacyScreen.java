package legacybridge.backend;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client only: the screen for a LegacyMenu (D17). It runs the mod's own 1.12.2 window (IC2's
 * DynamicGui) for the background and foreground, drawn through LegacyGuiDraw; slots, items, the
 * carried stack and item tooltips are the modern screen's. The legacy window is built on the client from
 * the client's copy of the tile entity (multiplayer, 2026-11-13); mouse and keys reach it first.
 */
final class LegacyScreen extends AbstractContainerScreen<LegacyMenu> {
    legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer gui;
    /** The legacy window's container, kept even if its drawing fails (JEI's "+" asks the mod's handler with it). */
    legacybridge.v1122.net.minecraft.inventory.Container legacyContainer;
    private final LegacyGuiDraw draw = new LegacyGuiDraw();

    private LegacyScreen(LegacyMenu menu, Inventory inv, Component title, legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer gui) {
        super(menu, inv, title, gui != null ? gui.getXSize() : 176, gui != null ? gui.getYSize() : 166);
        this.gui = gui;
        this.legacyContainer = gui == null ? null : gui.field_147002_h;
        last = new java.lang.ref.WeakReference<>(this);
    }

    private static java.lang.ref.WeakReference<LegacyScreen> last = new java.lang.ref.WeakReference<>(null);

    /** The mod window the player has open, also while another screen (JEI's recipes) covers it; or null. */
    static LegacyScreen open(net.minecraft.world.entity.player.Player player) {
        var s = last.get();
        return s != null && s.menu == player.containerMenu ? s : null;
    }

    static void register(RegisterMenuScreensEvent e) {
        e.register(LegacyMenu.TYPE, LegacyScreen::create);
    }

    /** The mod's own window button (1.12.2's enchant packet): LegacyMenu.clickMenuButton on the server. */
    static void clickButton(int button) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player != null && mc.player.containerMenu instanceof LegacyMenu m) mc.gameMode.handleInventoryButtonClick(m.containerId, button);
    }
    /** windowClick from the mod's own window code: the slot by its number in the mod's container. */
    static void clickSlot(int legacySlot, int button, String type) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null || !(mc.player.containerMenu instanceof LegacyMenu m)) return;
        mc.gameMode.handleContainerInput(m.containerId, m.modernSlot(legacySlot), button, net.minecraft.world.inventory.ContainerInput.valueOf(type), mc.player);
    }
    static void sendChat(String text) {
        var c = net.minecraft.client.Minecraft.getInstance().getConnection();
        if (c == null || text == null || text.isBlank()) return;
        if (text.startsWith("/")) c.sendCommand(text.substring(1)); else c.sendChat(text);
    }
    private static net.minecraft.client.gui.components.ChatComponent chat() { return net.minecraft.client.Minecraft.getInstance().gui.hud.getChat(); }
    static void clearChat(boolean sentToo) { chat().clearMessages(sentToo); }
    static java.util.List<String> sentChat() { return new java.util.ArrayList<>(chat().getRecentChat()); }
    static void addSentChat(String line) { chat().addRecentChat(line); }
    static void nowPlaying(String text) { net.minecraft.client.Minecraft.getInstance().gui.hud.setNowPlaying(net.minecraft.network.chat.Component.literal(text)); }

    static LegacyScreen create(LegacyMenu menu, Inventory inv, Component title) {
        return new LegacyScreen(menu, inv, title, legacyGui(menu));
    }

    /** The mod's own window, made on this client from its own copy of the tile entity, as 1.12.2 did (the server sends the window's fields to it), or null. */
    private static legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer legacyGui(LegacyMenu menu) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return null;
        try {
            var world = LegacyWorlds.get(mc.level);
            var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
            lp.field_70170_p = world;
            LegacyMenus.syncInventory(mc.player, lp); // the client's legacy player holds what the modern one does (windows and JEI's "+" read it)
            var te = mc.level.getBlockEntity(menu.pos) instanceof LegacyBridgeBlockEntity b ? b.legacy() : null;
            Object made = legacybridge.v1122.net.minecraft.client.Minecraft.legacyBridgePending;
            legacybridge.v1122.net.minecraft.client.Minecraft.legacyBridgePending = null;
            if (made == null) made = LegacyMenus.clientGui(te, lp, world, menu.pos, menu.guiHandler, menu.guiId);
            if (made instanceof legacybridge.v1122.net.minecraft.client.gui.GuiScreen s) { // a mod may swap the window (Tinkers' wooden hopper). shortcut: cancelling isn't heeded
                var event = new legacybridge.v1122.net.minecraftforge.client.event.GuiOpenEvent(s);
                legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
                made = event.getGui();
            }
            if (!(made instanceof legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer) && !menu.guiHandler.isEmpty())
                LegacyBridgeMod.LOG.warn("legacy gui handler {} id {} gave {}; showing slots only", menu.guiHandler, menu.guiId, made);
            return made instanceof legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer g ? g : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy window for {} failed; showing slots only", menu.pos, e);
            return null;
        }
    }

    private void legacy(String what, Runnable r) {
        if (gui == null) return;
        NeoForgeBackend.guiDraw = draw;
        try {
            holding(menu.getCarried()); // 1.12.2 widgets ask the player what is on the cursor (Mystcraft's page strip takes it)
            r.run();
            legacybridge.facade.client.LegacyWorldRender.endView(); // a view the mod never switched back from
            draw.endScissors(); // a scissor the mod left on mustn't clip the rest of the screen
        } catch (RuntimeException | LinkageError e) {
            draw.endScissors();
            LegacyBridgeMod.LOG.error("legacy window {} failed in {}; showing slots only from now on", gui.getClass().getName(), what, e);
            gui = null;
        }
    }

    private static void holding(net.minecraft.world.item.ItemStack carried) {
        var p = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        if (p == null) return;
        var held = LegacyStacks.toLegacy(carried);
        p.field_71071_by.func_70437_b(held == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : held);
    }

    @Override
    protected void init() {
        super.init();
        if (gui != null) legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71462_r = gui; // currentScreen: packet handlers (Tinkers' tool selection) look for their GuiScreen there
        legacy("init", () -> { gui.func_146280_a(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x(), width, height); LegacyClientEvents.initGui(gui); });
        if (gui != null) { // a mod may size its window only now (Mystcraft's desk and book): clicks outside and JEI's list go by these
            size("imageWidth", gui.getXSize());
            size("imageHeight", gui.getYSize());
        }
    }

    private void size(String field, int value) {
        try {
            var f = AbstractContainerScreen.class.getDeclaredField(field);
            f.setAccessible(true);
            f.setInt(this, value);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractBackground(g, mouseX, mouseY, a);
        menu.followLegacySlots(legacyContainer);
        draw.g = g;
        if (gui == null) { // plain fallback: a panel with slot frames
            g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
            for (var s : menu.slots) g.fill(leftPos + s.x - 1, topPos + s.y - 1, leftPos + s.x + 17, topPos + s.y + 17, 0xFF8B8B8B);
            return;
        }
        covered = false;
        draw.underneath = () -> drawUnderneath(g, mouseX, mouseY);
        legacy("background", () -> gui.legacyBridgeBackground(a, mouseX, mouseY));
        draw.underneath = null;
        if (gui != null) { leftPos = gui.legacyBridgeCornerX; topPos = gui.legacyBridgeCornerY; } // the window's own corner: the slots and labels are placed from it
    }

    private boolean covered; // the slots and labels went in under the window's popup this frame

    /** The window cleared the depth buffer to draw over itself (Logistics Pipes' popups): slots and labels first, as 1.12.2 had them. */
    private void drawUnderneath(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (covered || !(gui instanceof legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer c) || !c.legacyBridgeContainerDrawn) return;
        g.pose().pushMatrix();
        g.pose().translate(c.legacyBridgeCornerX, c.legacyBridgeCornerY);
        leftPos = c.legacyBridgeCornerX;
        topPos = c.legacyBridgeCornerY;
        extractLabels(g, mouseX, mouseY);
        super.extractSlots(g, mouseX, mouseY);
        g.pose().popMatrix();
        covered = true;
    }

    @Override
    protected void extractSlots(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (!covered) super.extractSlots(g, mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (covered) return;
        draw.g = g;
        pointer(mouseX, mouseY, width, height);
        draw.originX = leftPos; // labels are drawn translated to the window's corner
        draw.originY = topPos;
        legacy("foreground", () -> gui.legacyBridgeForeground(mouseX, mouseY));
        draw.originX = draw.originY = 0;
    }

    // ---- input (K17): the legacy window gets the clicks first, as its own 1.12.2 screen did, then the modern slots
    private long clickedAt;

    /**
     * 1.12.2's click ran on the client first, asking the window's own slot whether the carried stack fits. Some slots tell the server something
     * there (the Aether's lore slot sends whether the item has lore, and the server takes it only then), so ask before the click goes.
     */
    @Override
    protected void slotClicked(net.minecraft.world.inventory.Slot slot, int slotId, int button, net.minecraft.world.inventory.ContainerInput input) {
        if (slot != null && legacyContainer != null && menu.clientLegacySlots != null && slot.index < menu.machineSlots && !menu.getCarried().isEmpty()) {
            try {
                var carried = LegacyStacks.toLegacy(menu.getCarried());
                if (carried != null) legacyContainer.func_75139_a(menu.clientLegacySlots[slot.index]).func_75214_a(carried);
            } catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("client isItemValid of {} failed", legacyContainer.getClass().getName(), e); }
        }
        super.slotClicked(slot, slotId, button, input);
    }

    static void pointer(int x, int y, int width, int height) {
        var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        legacybridge.v1122.org.lwjgl.input.Mouse.legacyBridgePointer(x * mc.field_71443_c / width, mc.field_71440_d - 1 - y * mc.field_71440_d / height);
    }

    /** A mouse event to the window's handleMouseInput, as 1.12.2 gave it every one (Logistics Pipes' 3D side view is worked from there). */
    static void mouseInput(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui, double x, double y, int width, int height, int wheel, int button, boolean down) {
        var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x(); // 1.12.2 windows scale the event themselves from window pixels
        legacybridge.v1122.org.lwjgl.input.Mouse.legacyBridgeEvent((int) (x * mc.field_71443_c / width), mc.field_71440_d - 1 - (int) (y * mc.field_71440_d / height), wheel, button, down);
        try { gui.legacyBridgeMouseInput(); }
        catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
        finally { legacybridge.v1122.org.lwjgl.input.Mouse.legacyBridgeEventDone(); }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent e, boolean doubleClick) {
        clickedAt = System.currentTimeMillis();
        legacy("mouse click", () -> {
            try { gui.legacyBridgeMouseClicked((int) e.x(), (int) e.y(), LegacyKeys.legacyButton(e.button())); }
            catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
            mouseInput(gui, e.x(), e.y(), width, height, 0, LegacyKeys.legacyButton(e.button()), true);
        });
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e) {
        legacy("mouse release", () -> {
            gui.legacyBridgeMouseReleased((int) e.x(), (int) e.y(), LegacyKeys.legacyButton(e.button()));
            mouseInput(gui, e.x(), e.y(), width, height, 0, LegacyKeys.legacyButton(e.button()), false);
        });
        return super.mouseReleased(e);
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent e, double dx, double dy) {
        legacy("mouse drag", () -> {
            gui.legacyBridgeMouseDragged((int) e.x(), (int) e.y(), LegacyKeys.legacyButton(e.button()), System.currentTimeMillis() - clickedAt);
            mouseInput(gui, e.x(), e.y(), width, height, 0, -1, false);
        });
        return super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        legacy("mouse wheel", () -> mouseInput(gui, x, y, width, height, (int) (scrollY * 120), -1, false));
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    // 1.12.2 gave a window one keyTyped(char, key code) per key; modern gives the key, then (for text) its character
    private net.minecraft.client.input.KeyEvent pendingKey;

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent e) {
        if (gui == null) return super.keyPressed(e);
        legacy("key event", () -> { // Forge's KeyboardInputEvent: the Aether's accessories key closes its window
            legacybridge.v1122.org.lwjgl.input.Keyboard.legacyBridgeEvent(legacybridge.v1122.org.lwjgl.input.Keyboard.legacyBridgeFromModern(e.key()), true);
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent.KeyboardInputEvent(gui));
        });
        if (minecraft.gui.screen() != this) return true;
        int k = e.key(); // 26.3 key codes are USB HID numbers: 4..39 letters and digits, 44..56 space and punctuation, 84..99 keypad
        boolean keypadText = k >= 84 && k <= 99 && k != 88 && (e.modifiers() & com.mojang.blaze3d.platform.InputConstants.MOD_NUM_LOCK) != 0;
        // The inventory key is a letter, so it would wait for a character event; that event isn't sure to come on a screen with no
        // text box, which left E dead on windows (ProjectE's tablet). 1.12.2's GuiContainer.keyTyped closed on it, but a window with a focused text box
        // (ProjectE's search) takes the letter and doesn't close: the window gets the key with its letter first, the modern screen closes only if the window left it unused.
        if (minecraft.options.keyInventory.matches(e)) {
            pendingKey = null;
            char c = k >= 4 && k <= 29 ? (char) ((e.modifiers() & com.mojang.blaze3d.platform.InputConstants.MOD_SHIFT) != 0 ? 'A' + k - 4 : 'a' + k - 4) : 0; // shortcut: letter keys only, as the default binding E
            return legacyKey(c, e) || super.keyPressed(e);
        }
        boolean text = ((k >= 4 && k <= 39) || (k >= 44 && k <= 56) || keypadText) && !e.hasControlDown(); // a character follows
        if (text) { pendingKey = e; return true; }
        pendingKey = null;
        return legacyKey((char) 0, e) || super.keyPressed(e);
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharacterEvent e) {
        var key = pendingKey;
        pendingKey = null;
        if (gui == null || key == null) return super.charTyped(e);
        return legacyKey((char) e.codepoint(), key) || super.keyPressed(key); // unused by the window: the modern screen's own keys (inventory key closes it)
    }

    /** True if the legacy window used the key. */
    private boolean legacyKey(char c, net.minecraft.client.input.KeyEvent e) {
        boolean[] used = {false};
        legacy("key", () -> {
            try { used[0] = gui.legacyBridgeKeyTyped(c, legacybridge.v1122.org.lwjgl.input.Keyboard.legacyBridgeFromModern(e.key())); }
            catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
        });
        return used[0];
    }

    /**
     * Test aid: click a legacy text box named `field` (ProjectE's search box), type "x" then the inventory key ("e") through this screen's own key events, and
     * report the box's text and whether the window is still open: typing must reach the box and the inventory key must not close the window while it is focused.
     */
    String typingCheck(String field) {
        try {
            var box = (legacybridge.v1122.net.minecraft.client.gui.GuiTextField) LegacySmokeMachines.slot(gui, field);
            double cx = box.field_146209_f + box.field_146218_h / 2.0, cy = box.field_146210_g + box.field_146219_i / 2.0;
            mouseClicked(new net.minecraft.client.input.MouseButtonEvent(cx, cy, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
            int eKey = inventoryKey();
            int xKey = eKey < 30 ? 27 : 88;
            boolean focused = box.func_146206_l();
            keyPressed(new net.minecraft.client.input.KeyEvent(xKey, 0, 0)); charTyped(new net.minecraft.client.input.CharacterEvent('x'));
            keyPressed(new net.minecraft.client.input.KeyEvent(eKey, 0, 0)); charTyped(new net.minecraft.client.input.CharacterEvent('e'));
            boolean open = minecraft.gui.screen() == this;
            return (focused && "xe".equals(box.func_146179_b()) && open ? "ok" : "FAIL") + " focused " + focused + ", text '" + box.func_146179_b() + "', window still open " + open;
        } catch (ReflectiveOperationException | RuntimeException ex) { return "FAIL " + ex; }
    }

    private int inventoryKey() {
        for (int k = 1; k < 400; k++) if (minecraft.options.keyInventory.matches(new net.minecraft.client.input.KeyEvent(k, 0, 0))) return k;
        return -1;
    }

    /** Test aid: outside the text box the inventory key closes the window. */
    String closesOnE(String field) {
        try {
            ((legacybridge.v1122.net.minecraft.client.gui.GuiTextField) LegacySmokeMachines.slot(gui, field)).func_146195_b(false);
            keyPressed(new net.minecraft.client.input.KeyEvent(inventoryKey(), 0, 0));
            return minecraft.gui.screen() == this ? "FAIL still open" : "ok";
        } catch (ReflectiveOperationException | RuntimeException ex) { return "FAIL " + ex; }
    }

    /** A window property from the server (1.12.2's SPacketWindowProperty): the open legacy window's container updates its progress bar. */
    static void windowProperty(int property, int value) {
        if (Minecraft.getInstance().gui.screen() instanceof LegacyScreen s && s.legacyContainer != null) s.legacyContainer.func_75137_b(property, value);
    }

    /** Test aid: the mod's own window class drawn here, or null when only the slots show. */
    String legacyGuiName() { return gui == null ? null : gui.getClass().getName(); }
    legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer legacyGui() { return gui; }

    void showcaseClickButtons() {
        for (int y = topPos + 4; y < topPos + 80; y += 6)
            for (int x = leftPos + 4; x < leftPos + imageWidth; x += 6) {
                int fx = x, fy = y;
                if (menu.slots.stream().anyMatch(s -> fx >= leftPos + s.x - 1 && fx < leftPos + s.x + 17 && fy >= topPos + s.y - 1 && fy < topPos + s.y + 17)) continue;
                legacy("showcase click", () -> {
                    try { gui.legacyBridgeMouseClicked(fx, fy, 0); gui.legacyBridgeMouseReleased(fx, fy, 0); }
                    catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
                });
            }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        fillLegacySlots();
        var late = legacybridge.v1122.net.minecraft.client.Minecraft.legacyBridgePending; // the mod's own packet (EnderStorage) can arrive after the server's menu
        if (gui == null && legacyContainer == null && late instanceof legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer g) {
            legacybridge.v1122.net.minecraft.client.Minecraft.legacyBridgePending = null;
            gui = g;
            legacyContainer = g.field_147002_h;
            legacy("init", () -> { gui.func_146280_a(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x(), width, height); LegacyClientEvents.initGui(gui); });
        }
        legacy("tick", () -> gui.func_73876_c());
    }

    private net.minecraft.world.item.ItemStack[] filled;

    /** 1.12.2 put each changed slot into the client's own container too: windows draw from it (the Aether's lore book reads its slot). */
    private void fillLegacySlots() {
        var map = menu.clientLegacySlots;
        if (legacyContainer == null || map == null) return;
        if (filled == null) java.util.Arrays.fill(filled = new net.minecraft.world.item.ItemStack[menu.machineSlots], net.minecraft.world.item.ItemStack.EMPTY);
        for (int i = 0; i < filled.length && i < map.length; i++) {
            var now = menu.slots.get(i).getItem();
            if (net.minecraft.world.item.ItemStack.matches(now, filled[i]) || map[i] < 0 || map[i] >= legacyContainer.field_75151_b.size()) continue;
            filled[i] = now.copy();
            try {
                var l = LegacyStacks.toLegacy(now);
                legacyContainer.func_75139_a(map[i]).func_75215_d(l != null ? l : legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
            } catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("client putStack of {} failed", legacyContainer.getClass().getName(), e); }
        }
    }

    @Override
    public void removed() {
        legacy("close", () -> gui.func_146281_b());
        holding(net.minecraft.world.item.ItemStack.EMPTY);
        var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        if (mc.field_71462_r == gui) mc.field_71462_r = null;
        if (NeoForgeBackend.guiDraw == draw) NeoForgeBackend.guiDraw = null;
        draw.g = null;
        super.removed();
    }

    /** Tint indexes asked per bridged block or item: 1.12.2 models use 0, layered item models 0..n. */
    private static final int TINTS = 4;

    /** Every bridged block tints as its mod's own colour handler says (1.12.2 BlockColors, D20); without one, untinted. */
    static void registerTints(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources e) {
        java.util.List<net.minecraft.client.color.block.BlockTintSource> sources = new java.util.ArrayList<>();
        for (int i = 0; i < TINTS; i++) sources.add(new LegacyBlockTint(i));
        for (var block : LegacyRegistration.blocks().values()) if (block instanceof LegacyBridgeBlock b) e.register(sources, b);
    }

    /** 1.12.2 colours are RGB; -1 means no tint. */
    private static int argb(int legacy) { return legacy == -1 ? -1 : 0xFF000000 | legacy; }

    /** What a colour handler may ask while a chunk's picture is built, on a worker thread: blocks and biome colours from the game's own safe view. shortcut: no tile entities (null), so a tint kept in one (Thaumcraft's filter tube) stays plain. */
    record TintView(net.minecraft.client.renderer.block.BlockAndTintGetter level) implements legacybridge.v1122.net.minecraft.world.IBlockAccess, legacybridge.facade.world.BiomeTints {
        private static net.minecraft.core.BlockPos at(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return new net.minecraft.core.BlockPos(p.func_177958_n(), p.func_177956_o(), p.func_177952_p()); }
        @Override public int grass(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return 0xFFFFFF & net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(level, at(p)); }
        @Override public int foliage(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return 0xFFFFFF & net.minecraft.client.renderer.BiomeColors.getAverageFoliageColor(level, at(p)); }
        @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState func_180495_p(legacybridge.v1122.net.minecraft.util.math.BlockPos p) {
            var s = NeoForgeWorldAccess.legacyState(level.getBlockState(at(p)));
            return s != null ? s : legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P();
        }
        @Override public boolean func_175623_d(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return level.getBlockState(at(p)).isAir(); }
        @Override public legacybridge.v1122.net.minecraft.tileentity.TileEntity func_175625_s(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return null; }
    }

    record LegacyBlockTint(int index) implements net.minecraft.client.color.block.BlockTintSource {
        @Override public int color(net.minecraft.world.level.block.state.BlockState state) { return colorInWorld(state, null, null); }
        @Override public int colorInWorld(net.minecraft.world.level.block.state.BlockState state, net.minecraft.client.renderer.block.BlockAndTintGetter level, net.minecraft.core.BlockPos pos) {
            if (!(state.getBlock() instanceof LegacyBridgeBlock b)) return -1;
            try {
                var colors = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_184125_al();
                if (!colors.legacyBridgeHas(b.legacy())) // a fluid block tints as its fluid (Forge's fluid renderer did)
                    return b.legacy() instanceof legacybridge.v1122.net.minecraftforge.fluids.IFluidBlock fb && fb.getFluid() != null ? 0xFF000000 | fb.getFluid().getColor() : -1;
                var lpos = pos == null ? null : new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
                return argb(colors.func_186724_a(b.legacyState(state), level == null || pos == null ? null : new TintView(level), lpos, index));
            } catch (RuntimeException ex) {
                return -1;
            }
        }
    }

    /** Item tint "legacybridge:legacy": the item's 1.12.2 ItemColors handler (written into item models of items that have one). */
    record LegacyItemTint(int index) implements net.minecraft.client.color.item.ItemTintSource {
        static final com.mojang.serialization.MapCodec<LegacyItemTint> CODEC = com.mojang.serialization.Codec.INT.fieldOf("index").xmap(LegacyItemTint::new, LegacyItemTint::index);
        @Override public int calculate(net.minecraft.world.item.ItemStack stack, net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.LivingEntity owner) {
            legacybridge.v1122.net.minecraft.item.Item legacy = stack.getItem() instanceof LegacyBridgeItem i ? i.legacy() : stack.getItem() instanceof LegacyBridgeBlockItem bi ? bi.legacy() : null;
            var colors = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().getItemColors();
            if (legacy == null || !colors.legacyBridgeHas(legacy)) return -1; // checked before converting the stack: this runs every frame
            try {
                return argb(colors.func_186728_a(LegacyStacks.toLegacy(stack), index));
            } catch (RuntimeException ex) {
                return -1;
            }
        }
        @Override public com.mojang.serialization.MapCodec<LegacyItemTint> type() { return CODEC; }
    }

    static void registerItemTints(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.ItemTintSources e) {
        e.register(net.minecraft.resources.Identifier.fromNamespaceAndPath("legacybridge", "legacy"), LegacyItemTint.CODEC);
    }

    /** A legacy window closing itself: as the player pressing Esc (a container tells the server). */
    static final class Close {
        static void now() {
            var mc = net.minecraft.client.Minecraft.getInstance();
            mc.execute(() -> { if (mc.player != null) mc.player.closeContainer(); else mc.gui.setScreen(null); });
        }
    }
}
