package legacybridge.backend;

import legacybridge.facade.backend.Backend;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Client only: a legacy window's draw calls (Backend.GuiDraw) onto 26.3's GUI renderer (D17). */
final class LegacyGuiDraw implements Backend.GuiDraw {
    /** Texture size used to pass fractional UVs through blit's integer source size. */
    private static final int T = 1 << 16;

    GuiGraphicsExtractor g; // null between frames: only measuring then
    /** Where the pose's origin is on screen: tooltips take screen coordinates, legacy code passes them in the pose's. */
    int originX, originY;
    private final Minecraft mc = Minecraft.getInstance();

    @Override public void blit(String texture, double x0, double y0, double x1, double y1, double u0, double v0, double u1, double v1, int argb) {
        Identifier id = Identifier.tryParse(texture);
        if (g == null || id == null) return;
        int x = (int) Math.round(x0), y = (int) Math.round(y0), w = (int) Math.round(x1) - x, h = (int) Math.round(y1) - y;
        if (w <= 0 || h <= 0) return;
        // 1.12.2 drew fractional sizes (a gauge part-filled); rounded to whole pixels, the texture is cut to match rather than stretched past its outline
        double su = (u1 - u0) / (x1 - x0), sv = (v1 - v0) / (y1 - y0);
        u0 += (x - x0) * su; v0 += (y - y0) * sv;
        u1 = u0 + w * su; v1 = v0 + h * sv;
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, (float) (u0 * T), (float) (v0 * T), w, h,
                (int) Math.round((u1 - u0) * T), (int) Math.round((v1 - v0) * T), T, T, argb);
    }

    @Override public void button(int x, int y, int w, int h, int state) {
        if (g == null || w <= 0 || h <= 0) return;
        String sprite = state == 2 ? "widget/button_highlighted" : state == 1 ? "widget/button" : "widget/button_disabled";
        g.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace(sprite), x, y, w, h);
    }

    @Override public void fill(double x0, double y0, double x1, double y1, int argb) {
        if (g != null) g.fill((int) Math.round(x0), (int) Math.round(y0), (int) Math.round(x1), (int) Math.round(y1), argb);
    }

    /** The last strings legacy code drew with the font (multiplayer.sh reads them to prove a mod's HUD text reached the screen). */
    static final java.util.List<String> RECENT_TEXT = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

    @Override public int text(String s, float x, float y, int argb, boolean shadow) {
        if (g != null) { g.text(mc.font, s, Math.round(x), Math.round(y), argb, shadow); if (RECENT_TEXT.size() >= 60) RECENT_TEXT.remove(0); RECENT_TEXT.add(s); }
        else legacybridge.facade.client.LegacyWorldRender.text(s, x, y, argb, shadow); // in the world (LegacyWorldLast)
        return Math.round(x) + textWidth(s) + (shadow ? 1 : 0);
    }

    @Override public int textWidth(String s) { return mc.font.width(s); }

    @Override public void item(legacybridge.v1122.net.minecraft.item.ItemStack stack, int x, int y) {
        if (g != null) g.item(LegacyStacks.toModern(stack), x, y);
    }

    @Override public void itemDecorations(legacybridge.v1122.net.minecraft.item.ItemStack stack, int x, int y, String countText) {
        if (g != null) g.itemDecorations(mc.font, LegacyStacks.toModern(stack), x, y, countText);
    }

    @Override public void tooltip(java.util.List<String> lines, int x, int y) {
        if (g != null) g.setTooltipForNextFrame(mc.font, lines.stream().map(s -> Component.literal(s).getVisualOrderText()).toList(), x + originX, y + originY);
    }

    private int scissors; // how many we pushed (the screen's own scissors stay untouched)

    /** glScissor's window pixels (bottom-left origin) as GUI coordinates; the modern scissor applies the pose, so its translation is taken off. */
    @Override public void scissor(int x, int y, int width, int height) {
        if (g == null) return;
        var w = mc.getWindow();
        double s = w.getGuiScale(), h = w.getHeight();
        var pose = g.pose();
        float tx = pose.m20(), ty = pose.m21();
        g.enableScissor((int) Math.floor(x / s - tx), (int) Math.floor((h - y - height) / s - ty), (int) Math.ceil((x + width) / s - tx), (int) Math.ceil((h - y) / s - ty));
        scissors++;
    }

    void endScissors() { while (scissors > 0) noScissor(); }

    @Override public void noScissor() {
        if (g != null && scissors > 0) { g.disableScissor(); scissors--; }
    }

    @Override public void push() { if (g != null) g.pose().pushMatrix(); }
    @Override public void pop() { if (g != null) g.pose().popMatrix(); }
    @Override public void translate(double x, double y) { if (g != null) g.pose().translate((float) x, (float) y); }
    @Override public void scale(double x, double y) { if (g != null) g.pose().scale((float) x, (float) y); }
    @Override public boolean drawingScreen() { return g != null; }
    @Override public int windowWidth() { return mc.getWindow().getWidth(); }
    @Override public int windowHeight() { return mc.getWindow().getHeight(); }
    /** What 1.12.2 had already drawn under a new layer and the modern screen only draws later (a container's slots). */
    Runnable underneath;
    @Override public void newLayer() {
        if (g == null) return;
        if (underneath != null) underneath.run();
        g.nextStratum();
    }
    @Override public void view(int x, int y, int width, int height, java.util.List<legacybridge.facade.client.LegacyWorldRender.Quad> quads) {
        if (g == null) return;
        double s = mc.getWindow().getGuiScale(), h = mc.getWindow().getHeight();
        g.submitPictureInPictureRenderState(new LegacyViewRender.State((int) Math.round(x / s), (int) Math.round((h - y - height) / s),
                (int) Math.round((x + width) / s), (int) Math.round((h - y) / s), g.peekScissorStack(), quads));
    }
    @Override public int guiWidth() { return mc.getWindow().getGuiScaledWidth(); }
    @Override public int guiHeight() { return mc.getWindow().getGuiScaledHeight(); }
    @Override public int guiScale() { return (int) mc.getWindow().getGuiScale(); }
    @Override public boolean shiftDown() { return mc.hasShiftDown(); }
    @Override public boolean ctrlDown() { return mc.hasControlDown(); }

    static java.io.InputStream resource(String namespace, String path) {
        try {
            var r = Minecraft.getInstance().getResourceManager().getResource(Identifier.fromNamespaceAndPath(namespace, path.toLowerCase(java.util.Locale.ROOT)));
            if (r.isPresent()) return r.get().open();
        } catch (java.io.IOException | RuntimeException e) {
            // not loaded yet (mods ask while the client is still adding its packs): read the mod jars instead
        }
        if (namespace.equals("minecraft")) try { // ...and vanilla's own files (IC2 Classic reads the item/block display models then)
            var v = Minecraft.getInstance().getVanillaPackResources().fullResources().getResource(net.minecraft.server.packs.PackType.CLIENT_RESOURCES, Identifier.fromNamespaceAndPath(namespace, path.toLowerCase(java.util.Locale.ROOT)));
            if (v != null) return v.get();
        } catch (java.io.IOException | RuntimeException e) {
            // not there either
        }
        if (namespace.equals("minecraft")) { // 1.12.2's texture names (textures/blocks/sponge.png) as today's (textures/block/sponge.png): Tinkers tints vanilla pngs by their old names
            String today = LegacyModelFixes.vanillaTexturePath(path.toLowerCase(java.util.Locale.ROOT));
            if (!today.equals(path.toLowerCase(java.util.Locale.ROOT))) return resource(namespace, today);
        }
        return fromLegacyJars(namespace, path);
    }

    /** assets/<namespace>/<path> from the legacy mods' jars, the namespace's own mod first; exact case, then lower case. */
    static java.io.InputStream fromLegacyJars(String namespace, String path) {
        java.util.List<legacybridge.facade.lifecycle.LegacyModContainer> mods = new java.util.ArrayList<>();
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().getModList())
            if (o instanceof legacybridge.facade.lifecycle.LegacyModContainer c && c.getSource() != null)
                if (c.getModId().equals(namespace)) mods.add(0, c); else mods.add(c);
        for (var c : mods) {
            try (var zip = new java.util.zip.ZipFile(c.getSource())) {
                for (String p : new String[] {path, path.toLowerCase(java.util.Locale.ROOT)}) {
                    var e = zip.getEntry("assets/" + namespace + "/" + p);
                    if (e != null) return new java.io.ByteArrayInputStream(zip.getInputStream(e).readAllBytes());
                }
            } catch (java.io.IOException | RuntimeException ignored) { }
        }
        return null;
    }

    /** Pixels legacy code uploaded itself (raw GL) as modern dynamic textures. Client only, like this class. */
    static final class Textures {
        static void paintAtlas(int[][] levels, int width, int height, int x, int y) {
            LegacyNetwork.Client.runOnClient(() -> {
                var texture = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).getTexture();
                for (int l = 0; l < Math.min(levels.length, texture.getMipLevels()); l++) {
                    int w = width >> l, h = height >> l;
                    if (w <= 0 || h <= 0 || levels[l] == null || levels[l].length < w * h) break;
                    try (var image = new com.mojang.blaze3d.platform.NativeImage(w, h, false)) {
                        for (int py = 0; py < h; py++) for (int px = 0; px < w; px++) image.setPixel(px, py, levels[l][py * w + px]);
                        com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder().writeToTexture(texture, image, l, 0, x >> l, y >> l);
                    }
                }
            });
        }
        static void upload(String name, int width, int height, int[] argb) {
            LegacyNetwork.Client.runOnClient(() -> {
                var image = new com.mojang.blaze3d.platform.NativeImage(width, height, false);
                for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) image.setPixel(x, y, argb[y * width + x]);
                Minecraft.getInstance().getTextureManager().register(net.minecraft.resources.Identifier.parse(name), new net.minecraft.client.renderer.texture.DynamicTexture(() -> name, image));
            });
        }
        static void release(String name) { LegacyNetwork.Client.runOnClient(() -> Minecraft.getInstance().getTextureManager().release(net.minecraft.resources.Identifier.parse(name))); }
    }
}
