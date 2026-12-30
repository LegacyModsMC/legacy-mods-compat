package legacybridge.backend;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import legacybridge.facade.client.LegacyWorldRender.Quad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

/** A legacy window's own 3D view (its glViewport): the captured quads drawn with a depth buffer into that part of the screen. Client only. */
final class LegacyViewRender extends PictureInPictureRenderer<LegacyViewRender.State> {
    /** GUI coordinates of the view; the quads in normalised device coordinates. */
    record State(int x0, int y0, int x1, int y1, ScreenRectangle scissorArea, java.util.List<Quad> quads) implements PictureInPictureRenderState {
        @Override public float scale() { return 1; }
        @Override public ScreenRectangle bounds() { return PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea); }
    }

    static void register(net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent e) { e.register(State.class, LegacyViewRender::new); }

    @Override public Class<State> getRenderStateClass() { return State.class; }
    @Override protected String getTextureLabel() { return "legacybridge window view"; }
    @Override protected float getTranslateY(int height, int guiScale) { return 0; } // from the top middle, y down

    @Override protected void renderToTexture(State state, PoseStack pose, SubmitNodeCollector collector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        float w = state.x1 - state.x0, h = state.y1 - state.y0;
        var placed = state.quads.stream().map(q -> {
            float[] p = new float[12];
            for (int v = 0; v < 4; v++) {
                p[v * 3] = q.xyz()[v * 3] * w / 2;
                p[v * 3 + 1] = (1 - q.xyz()[v * 3 + 1]) * h / 2;
                p[v * 3 + 2] = q.xyz()[v * 3 + 2] * 100; // nearer is smaller, as in device coordinates
            }
            // full bright: a window's view has its shading in the colours; this normal faces both of ENTITY_IN_UI's lights
            return new Quad(q.texture(), p, q.uv(), 0, -0.92F, -0.38F, q.argb(), q.argbs(), 0xF000F0, q.blend(), q.additive(), true, false, false);
        }).toList();
        LegacyTesr.submitQuads(placed, pose, collector, 0xF000F0);
    }
}
