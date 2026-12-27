package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.client.event.RenderTooltipEvent;
import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

/**
 * Client: Forge 1.12.2's RenderTooltipEvent.PostBackground and PostText, from a tooltip part of no size at the end of every item's tooltip.
 * Thaumcraft draws an item's aspects there, over blank lines its ItemTooltipEvent handler added.
 */
record LegacyTooltipDraw(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.List<String> lines) implements TooltipComponent, ClientTooltipComponent {
    private static final LegacyGuiDraw DRAW = new LegacyGuiDraw();
    /** Stands for the game's own container windows, which legacy code can't see: handlers check that the open screen is a GuiContainer. */
    private static final legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer WINDOW = new legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer(null) {};

    static void register(net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent e) { e.register(LegacyTooltipDraw.class, d -> d); }

    static void gather(net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents e) {
        ItemStack stack = e.getItemStack();
        var l = stack.isEmpty() ? null : LegacyStacks.toLegacy(stack);
        if (l == null || l.func_190926_b()) return;
        var lines = new java.util.ArrayList<String>();
        for (var part : e.getTooltipElements()) part.left().map(FormattedText::getString).ifPresent(lines::add);
        e.getTooltipElements().add(com.mojang.datafixers.util.Either.right(new LegacyTooltipDraw(l, lines)));
    }

    /** Runs legacy tooltip code with the open vanilla container window visible to it as a GuiContainer. */
    static void inWindow(Runnable code) {
        var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        boolean stand = mc.field_71462_r == null && net.minecraft.client.Minecraft.getInstance().gui.screen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>;
        if (stand) mc.field_71462_r = WINDOW;
        var before = NeoForgeBackend.guiDraw;
        if (before == null) NeoForgeBackend.guiDraw = DRAW; // the real font's widths: Thaumcraft counts the spaces its icons need
        try { code.run(); } finally { NeoForgeBackend.guiDraw = before; if (stand) mc.field_71462_r = null; }
    }

    @Override public int getHeight(Font font) { return 0; }
    @Override public int getWidth(Font font) { return 0; }

    /** y is the tooltip's bottom here: this part is the last and has no height. shortcut: a long line the game wrapped still counts as one of the lines handlers see */
    @Override public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor g) {
        var before = NeoForgeBackend.guiDraw;
        DRAW.g = g;
        NeoForgeBackend.guiDraw = DRAW;
        try {
            inWindow(() -> {
                var f = legacybridge.v1122.net.minecraft.client.gui.FontRenderer.LEGACY_BRIDGE;
                int top = y - h - 2; // h leaves out the gap under the last line
                ForgeHooks.legacyBridgePost(new RenderTooltipEvent.PostBackground(stack, lines, x, top, f, w, h));
                ForgeHooks.legacyBridgePost(new RenderTooltipEvent.PostText(stack, lines, x, top, f, w, h));
            });
        } finally {
            DRAW.endScissors();
            DRAW.g = null;
            NeoForgeBackend.guiDraw = before;
        }
    }
}
