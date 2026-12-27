package legacybridge.backend;

import legacybridge.v1122.net.minecraft.client.gui.GuiScreen;
import legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer;
import legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainerCreative;
import legacybridge.v1122.net.minecraft.client.gui.inventory.GuiInventory;
import legacybridge.v1122.net.minecraftforge.client.event.EntityViewRenderEvent;
import legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent;
import legacybridge.v1122.net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Forge 1.12.2's client events that hang on the game's own screens: InitGuiEvent, with the buttons mods add to the inventory (Aether accessories, Baubles). Client only.
 */
final class LegacyClientEvents {
    private LegacyClientEvents() {}

    /** The legacy stand-in of the survival inventory, or of the creative one's inventory tab, while it shows. */
    private static GuiContainer inventory;
    private static net.minecraft.client.gui.screens.Screen standsFor;
    private static int left, top; // the panel's corner when the mod placed its buttons: the recipe book moves it
    private static final LegacyGuiDraw DRAW = new LegacyGuiDraw();

    /** What the camera is in. shortcut: a mod's fluid fills its whole block here, so its fog starts a little above a shallow one. */
    private static legacybridge.v1122.net.minecraft.block.state.IBlockState cameraIn(net.minecraft.client.Camera camera) {
        return LegacyWorlds.get(Minecraft.getInstance().level).func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(camera.blockPosition().getX(), camera.blockPosition().getY(), camera.blockPosition().getZ()));
    }

    static void fogColor(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor e) {
        if (Minecraft.getInstance().level == null) return;
        var event = new EntityViewRenderEvent.FogColors(cameraIn(e.getCamera()), e.getPartialTick(), e.getRed(), e.getGreen(), e.getBlue());
        post(event);
        e.setRed(event.getRed()); e.setGreen(event.getGreen()); e.setBlue(event.getBlue());
    }

    /** The density of a mod's fog this frame (its fluid, Thaumcraft's flux), 0 for none. */
    static float fogDensity;

    static void fog(net.neoforged.neoforge.client.event.ViewportEvent.RenderFog e) {
        if (Minecraft.getInstance().level == null) return;
        var state = cameraIn(e.getCamera());
        var event = new EntityViewRenderEvent.FogDensity(state, e.getPartialTick(), 0.1F);
        legacybridge.v1122.org.lwjgl.opengl.GL11.legacyBridgeFogDensity = 0;
        if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event)) fogDensity = event.getDensity();
        else {
            if (e.getType() == net.minecraft.world.level.material.FogType.NONE || e.getType() == net.minecraft.world.level.material.FogType.ATMOSPHERIC) post(new EntityViewRenderEvent.RenderFogEvent(state, e.getPartialTick()));
            fogDensity = legacybridge.v1122.org.lwjgl.opengl.GL11.legacyBridgeFogDensity;
        }
        if (fogDensity <= 0) return;
        float far = 3 / fogDensity; // 1.12.2 faded by e^(-density * distance): 95% there
        if (far >= e.getFarPlaneDistance()) return;
        e.setNearPlaneDistance(0);
        e.setFarPlaneDistance(far);
        e.getFogData().skyEnd = Math.min(e.getFogData().skyEnd, far);
        e.getFogData().cloudEnd = Math.min(e.getFogData().cloudEnd, far);
    }

    static void overlay(net.neoforged.neoforge.client.event.ExtractBlockScreenEffectEvent e) {
        var player = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        if (player != null && legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new RenderBlockOverlayEvent(player, RenderBlockOverlayEvent.OverlayType.valueOf(e.getOverlayType().name())))) e.setCanceled(true);
    }

    static void initGui(GuiScreen gui) {
        post(new GuiScreenEvent.InitGuiEvent.Post(gui, gui.field_146292_n));
    }

    static void screenInit(ScreenEvent.Init.Post e) {
        if (e.getScreen() instanceof CreativeModeInventoryScreen) { standsFor = null; inventory = null; } // its tab is watched as it draws or is clicked
        else if (e.getScreen() instanceof InventoryScreen screen) standIn(screen);
    }

    private static void standIn(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen) {
        var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        if (mc.field_71439_g == null) return;
        var gui = screen instanceof InventoryScreen ? new GuiInventory(mc.field_71439_g) : new GuiContainerCreative(mc.field_71439_g);
        standsFor = screen;
        gui.field_146297_k = mc;
        gui.field_146294_l = screen.width;
        gui.field_146295_m = screen.height;
        gui.field_147003_i = left = screen.getLeftPos();
        gui.field_147009_r = top = screen.getTopPos();
        if (gui.field_146292_n == null) gui.field_146292_n = new java.util.ArrayList<>();
        inventory = gui;
        initGui(gui);
    }

    /** The creative screen has its stand-in while its inventory tab is open. Asked at a click too: the tab may have changed since the last frame. */
    private static void watchTab(net.minecraft.client.gui.screens.Screen screen) {
        if (!(screen instanceof CreativeModeInventoryScreen creative)) return;
        if (!creative.isInventoryOpen()) { standsFor = null; inventory = null; }
        else if (standsFor != creative) standIn(creative);
    }

    static void screenRender(ScreenEvent.Render.Post e) {
        watchTab(e.getScreen());
        if (inventory == null || !(e.getScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen) || screen != standsFor) return;
        var before = NeoForgeBackend.guiDraw;
        NeoForgeBackend.guiDraw = DRAW;
        DRAW.g = e.getGuiGraphics();
        try {
            for (var o : inventory.field_146292_n) {
                var b = (legacybridge.v1122.net.minecraft.client.gui.GuiButton) o;
                b.field_146128_h += screen.getLeftPos() - left;
                b.field_146129_i += screen.getTopPos() - top;
            }
            left = screen.getLeftPos();
            top = screen.getTopPos();
            for (var o : inventory.field_146292_n)
                ((legacybridge.v1122.net.minecraft.client.gui.GuiButton) o).func_191745_a(inventory.field_146297_k, e.getMouseX(), e.getMouseY(), e.getPartialTick());
        } catch (RuntimeException | LinkageError ex) {
            LegacyBridgeMod.LOG.error("a mod's inventory button failed to draw; hiding them", ex);
            inventory = null;
        } finally {
            DRAW.endScissors();
            DRAW.g = null;
            NeoForgeBackend.guiDraw = before;
        }
    }

    static void screenClick(ScreenEvent.MouseButtonPressed.Pre e) {
        watchTab(e.getScreen());
        if (inventory == null || e.getScreen() != standsFor || e.getButton() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return;
        int x = (int) e.getMouseX(), y = (int) e.getMouseY();
        for (var o : inventory.field_146292_n)
            if (((legacybridge.v1122.net.minecraft.client.gui.GuiButton) o).func_146116_c(inventory.field_146297_k, x, y)) {
                try { inventory.legacyBridgeMouseClicked(x, y, 0); }
                catch (java.io.IOException | RuntimeException | LinkageError ex) { LegacyBridgeMod.LOG.error("a mod's inventory button failed", ex); }
                e.setCanceled(true);
                return;
            }
    }

    private static void post(legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event e) {
        // one mod's failing handler must not cut the others out (iChunUtil's ran before the Aether's accessory button)
        try { legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(e, (mod, ex) -> LegacyBridgeMod.LOG.error("{}: handler of {} failed", mod, e.getClass().getName(), ex)); }
        catch (RuntimeException | LinkageError ex) { LegacyBridgeMod.LOG.error("legacy handler of {} failed", e.getClass().getSimpleName(), ex); }
    }

    static void drawPlayer(int x, int y, int scale, float mouseX, float mouseY) {
        var player = Minecraft.getInstance().player;
        if (player != null && NeoForgeBackend.guiDraw instanceof LegacyGuiDraw draw && draw.g != null)
            InventoryScreen.extractEntityInInventoryFollowsMouse(draw.g, x - 25, y - 67, x + 24, y + 3, scale, 0.0625F, mouseX, mouseY, player);
    }

    /** displayGuiScreen(new GuiInventory(player)). */
    static void openInventory() {
        var mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player == null) return;
            mc.player.closeContainer();
            mc.gui.setScreen(new InventoryScreen(mc.player));
        });
    }
}
