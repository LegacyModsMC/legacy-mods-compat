package legacybridge.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import legacybridge.facade.client.LegacyWorldRender;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Client (D20 TESRs): a bridge block entity whose legacy tile entity has a 1.12.2 TileEntitySpecialRenderer
 * (ClientRegistry.bindTileEntitySpecialRenderer) is drawn by it: the mod's render code runs against the
 * facade's fixed-function emulation (LegacyWorldRender) and the quads it drew are submitted as modern geometry.
 */
final class LegacyTesr implements BlockEntityRenderer<LegacyBridgeBlockEntity, LegacyTesr.State> {
    static final class State extends BlockEntityRenderState {
        List<LegacyWorldRender.Quad> quads = List.of();
        List<LegacyWorldRender.Text> texts = List.of();
        LegacyDrawn things = LegacyDrawn.NONE; // items, blocks and mobs
        List<LegacyPortalView.View> portalViews = List.of();
    }

    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet(); // logged once per renderer
    private static final java.util.Set<String> DRAWN = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** Kept in this client-only class: a dedicated server must never load it. */
    static void register(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(LegacyBridgeBlockEntity.TYPE, ctx -> new LegacyTesr());
    }

    @Override public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(LegacyBridgeBlockEntity be, State state, float partialTicks, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(be, state, breakProgress);
        state.quads = List.of();
        state.texts = List.of();
        state.things = LegacyDrawn.NONE;
        var te = be.legacy();
        state.portalViews = LegacyPortalView.extract(te);
        var dispatcher = legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.field_147556_a;
        var tesr = te == null ? null : dispatcher.func_147547_b(te);
        if (tesr == null || be.getLevel() == null) return;
        dispatcher.field_147550_f = LegacyWorlds.get(be.getLevel());
        String name = tesr.getClass().getName();
        LegacyWorldRender.begin();
        // 1.12.2 draws from the camera, the pose here is at the block's corner: start the legacy matrix at (eye - block) and hand over (block - eye) as tileX/Y/Z, so code that works
        // from the tile (translate(x, y, z)) is unchanged and code that works from the world origin (BuildCraft's lasers: translate(-eye)) lands on the right place
        var eye = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        Vec3 ev = eye == null ? Vec3.atLowerCornerOf(be.getBlockPos()) : new Vec3(eye.field_70142_S + (eye.field_70165_t - eye.field_70142_S) * partialTicks, eye.field_70137_T + (eye.field_70163_u - eye.field_70137_T) * partialTicks, eye.field_70136_U + (eye.field_70161_v - eye.field_70136_U) * partialTicks); // 1.12's origin is the interpolated feet, not the eye
        double bx = be.getBlockPos().getX(), by = be.getBlockPos().getY(), bz = be.getBlockPos().getZ();
        dispatcher.field_147560_j = ev.x; dispatcher.field_147561_k = ev.y; dispatcher.field_147558_l = ev.z; // entityX/Y/Z: TESRs read the camera here
        legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.field_147554_b = ev.x; // staticPlayerX/Y/Z: the same point
        legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.field_147555_c = ev.y;
        legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.field_147552_d = ev.z;
        LegacyWorldRender.translate(ev.x - bx, ev.y - by, ev.z - bz);
        var gui = NeoForgeBackend.guiDraw;
        NeoForgeBackend.guiDraw = LegacyWorldLast.FONT;
        try {
            for (int pass = 0; pass < 2; pass++) { // solid things, then see-through ones, as the tile asks
                if (!te.shouldRenderInPass(pass)) continue;
                legacybridge.v1122.net.minecraftforge.client.MinecraftForgeClient.legacyBridgePass = pass;
                LegacyWorldRender.push();
                tesr.func_192841_a(te, bx - ev.x, by - ev.y, bz - ev.z, partialTicks, -1, 1F);
                LegacyWorldRender.pop();
            }
        } catch (RuntimeException | LinkageError e) {
            if (FAILED.add(name)) LegacyBridgeMod.LOG.error("legacy renderer {} failed (logged once)", name, e);
        } finally {
            NeoForgeBackend.guiDraw = gui;
            legacybridge.v1122.net.minecraftforge.client.MinecraftForgeClient.legacyBridgePass = 0;
            state.quads = LegacyWorldRender.end();
            state.texts = LegacyWorldRender.texts();
            state.things = LegacyDrawn.take();
        }
        if (!(state.quads.isEmpty() && state.things.isEmpty()) && DRAWN.add(name)) LegacyBridgeMod.LOG.info("legacy renderer {} draws {} quads and {} items, blocks or mobs", name, state.quads.size(), state.things.size());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.portalViews.isEmpty()) LegacyPortalView.submit(state.portalViews, state.blockPos, pose, collector);
        LegacyWorldLast.submitTexts(state.texts, pose, collector, state.lightCoords);
        state.things.submit(pose, collector, camera, state.lightCoords);
        if (state.quads.isEmpty()) return;
        LegacyEntityRenderer.submitQuads(state.quads, pose, collector, state.lightCoords);
    }

    /** Quads the legacy code drew, by texture, as modern custom geometry (also LegacyWorldLast's). */
    /** Drawn with blending on and a corner short of opaque: a see-through preview (Logistics Pipes' pipe to be placed). */
    static boolean seeThrough(LegacyWorldRender.Quad q) {
        if (!q.blend()) return false;
        for (int v = 0; v < 4; v++) if (q.argb(v) >>> 24 < 255) return true;
        return false;
    }

    static void submitQuads(List<LegacyWorldRender.Quad> all, PoseStack pose, SubmitNodeCollector collector, int blockLight) {
        java.util.Map<String, java.util.List<LegacyWorldRender.Quad>> byTexture = new java.util.LinkedHashMap<>();
        for (var q : all) byTexture.computeIfAbsent((q.additive() ? "+" : seeThrough(q) ? "~" : "") + q.texture(), k -> new java.util.ArrayList<>()).add(q);
        byTexture.forEach((key, quads) -> {
            boolean additive = quads.get(0).additive();
            boolean translucent = !additive && seeThrough(quads.get(0));
            Identifier id = Identifier.tryParse(additive || translucent ? key.substring(1) : key);
            if (id == null) return;
            collector.submitCustomGeometry(pose, additive ? RenderTypes.energySwirl(id, 0F, 0F) : translucent ? RenderTypes.entityTranslucent(id) : RenderTypes.entityCutout(id), (p, buffer) -> {
                for (var q : quads) {
                    int light = q.light() >= 0 ? q.light() : blockLight;
                    for (int v = 0; v < 4; v++)
                        buffer.addVertex(p, q.xyz()[v * 3], q.xyz()[v * 3 + 1], q.xyz()[v * 3 + 2])
                                .setColor(q.argb(v)).setUv(q.uv()[v * 2], q.uv()[v * 2 + 1])
                                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, q.nx(), q.ny(), q.nz());
                }
            });
        });
    }

    /** Big models (wind rotors reach several blocks out) stay drawn while any of them is in view; the tile's own 1.12 box widens it (BuildCraft quarry: its mining area, markers: everywhere). */
    @Override public AABB getRenderBoundingBox(LegacyBridgeBlockEntity be) {
        AABB box = new AABB(be.getBlockPos()).inflate(6);
        var te = be.legacy();
        legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB own;
        try { own = te == null ? null : te.getRenderBoundingBox(); } catch (RuntimeException e) { own = null; } // mod code, called every frame
        if (own == legacybridge.v1122.net.minecraft.tileentity.TileEntity.INFINITE_EXTENT_AABB) return AABB.INFINITE;
        return own == null ? box : box.minmax(new AABB(own.field_72340_a, own.field_72338_b, own.field_72339_c, own.field_72336_d, own.field_72337_e, own.field_72334_f));
    }

    /** Drawn off screen too: 1.12 drew a tile whose box was in view even when its own chunk was not (quarry frame from inside the hole). The box above still culls it. */
    // shortcut: every bridge block entity is checked each frame, not only those with a TESR; cache per type if frame time suffers
    @Override public boolean shouldRenderOffScreen() { return true; }

    /** 1.12's draw distance is the tile's own (getMaxRenderDistanceSquared, 64 blocks unless overridden; BuildCraft quarry: unlimited). */
    @Override public boolean shouldRender(LegacyBridgeBlockEntity be, Vec3 camera) {
        var te = be.legacy();
        double max = te == null ? 4096.0D : te.func_145833_n();
        return Vec3.atCenterOf(be.getBlockPos()).distanceToSqr(camera) < max;
    }
}
