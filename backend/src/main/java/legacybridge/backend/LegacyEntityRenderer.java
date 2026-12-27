package legacybridge.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import legacybridge.facade.client.LegacyWorldRender;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Client (D20 note "mod entities"): a bridged mod entity is drawn by the 1.12.2 Render its mod registered
 * (RenderingRegistry.registerEntityRenderingHandler), as LegacyTesr does for tile entities: at extract time the legacy
 * doRender runs at the entity's position (0,0,0 in its pose) against the fixed-function emulation, and the quads and
 * items it drew are submitted as modern geometry.
 */
final class LegacyEntityRenderer extends EntityRenderer<LegacyBridgeEntity, LegacyEntityRenderer.State> {
    static final class State extends EntityRenderState {
        List<LegacyWorldRender.Quad> quads = List.of();
        List<LegacyWorldRender.Text> texts = List.of(); // a pet's name
        final List<float[]> itemMatrices = new ArrayList<>();
        final List<ItemStackRenderState> items = new ArrayList<>();
        final List<net.minecraft.client.renderer.block.BlockModelRenderState> blocks = new ArrayList<>();
        final List<float[]> blockMatrices = new ArrayList<>();
        boolean hurt; // 1.12.2 tinted a hurt or dying creature red
        boolean flash; // the block was drawn again (white, untextured): 1.12.2 TNT-style flash
    }

    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final java.util.Set<String> DRAWN = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final java.util.Set<String> FLASHED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final ItemModelResolver itemModels;
    private final net.minecraft.client.renderer.block.BlockModelResolver blockModels;

    LegacyEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        itemModels = ctx.getItemModelResolver();
        blockModels = ctx.getBlockModelResolver();
    }

    /** Kept in this client-only class: a dedicated server must never load it. */
    static void register(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) {
        for (var type : LegacyBridgeEntity.types()) e.registerEntityRenderer(type, LegacyEntityRenderer::new);
    }

    static void registerLate(net.minecraft.world.entity.EntityType<LegacyBridgeEntity> type) {
        net.minecraft.client.renderer.entity.EntityRenderers.register(type, LegacyEntityRenderer::new);
    }

    @Override public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(LegacyBridgeEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.quads = List.of();
        state.texts = List.of();
        shadowRadius = 0;
        state.items.clear();
        state.itemMatrices.clear();
        state.blocks.clear();
        state.blockMatrices.clear();
        state.flash = false;
        var l = entity.legacy();
        state.hurt = l instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase living && (living.field_70737_aN > 0 || living.field_70725_aQ > 0);
        if (l != null) l = LegacyPlayerTick.Client.ownNear(l);
        var render = l == null ? null : legacybridge.v1122.net.minecraftforge.fml.client.registry.RenderingRegistry.legacyBridgeRender(l.getClass());
        if (render == null) return;
        var camera = entityRenderDispatcher.camera;
        var manager = legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager.LEGACY_BRIDGE;
        if (camera != null) { manager.field_78735_i = camera.yRot(); manager.field_78732_j = camera.xRot(); }
        var client = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        manager.field_78734_h = client.func_175606_aa();
        manager.field_78733_k = client.field_71474_y;
        manager.field_78724_e = client.func_110434_K(); // renderEngine: a layer binds its own texture through it (the Valkyrie Queen's halo)
        String name = render.getClass().getName();
        LegacyWorldRender.begin();
        List<LegacyWorldRender.Item> items = List.of();
        var gui = NeoForgeBackend.guiDraw;
        NeoForgeBackend.guiDraw = LegacyWorldLast.FONT; // measures and takes the words drawn
        try {
            float yaw = l.field_70126_B + (l.field_70177_z - l.field_70126_B) * partialTicks;
            render.func_76986_a(l, 0, 0, 0, yaw, partialTicks);
        } catch (RuntimeException | LinkageError e) {
            if (FAILED.add(name)) LegacyBridgeMod.LOG.error("legacy entity renderer {} failed (logged once)", name, e);
        } finally {
            NeoForgeBackend.guiDraw = gui;
            state.quads = LegacyWorldRender.end();
            state.texts = LegacyWorldRender.texts();
            items = LegacyWorldRender.items();
        }
        // 1.12.2 reads the shadow after drawing (a slime's grows with it); this renderer is the entity type's, and the game takes its shadow right after this
        shadowRadius = render.field_76989_e * (l instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving young && young.func_70631_g_() ? 0.5F : 1F);
        shadowStrength = render.legacyBridgeShadowOpaque();
        var seen = new java.util.HashSet<Object>();
        for (var b : LegacyWorldRender.blocks()) { // renderBlockBrightness (IC2's primed explosives)
            if (!seen.add(b.state())) { state.flash = true; if (FLASHED.add(name)) LegacyBridgeMod.LOG.info("legacy entity renderer {} flashes", name); continue; } // IC2 draws it a second time as its white flash
            var modern = NeoForgeWorldAccess.modernState((legacybridge.v1122.net.minecraft.block.state.IBlockState) b.state());
            if (modern == null) continue;
            var drawn = new net.minecraft.client.renderer.block.BlockModelRenderState();
            blockModels.update(drawn, modern, net.minecraft.client.renderer.entity.TntRenderer.BLOCK_DISPLAY_CONTEXT);
            state.blocks.add(drawn);
            state.blockMatrices.add(b.matrix());
        }
        for (var it : items) {
            var stack = LegacyStacks.toModern((legacybridge.v1122.net.minecraft.item.ItemStack) it.stack());
            if (stack.isEmpty()) continue;
            var s = new ItemStackRenderState();
            itemModels.updateForNonLiving(s, stack, display(it.transform()), entity);
            state.items.add(s);
            state.itemMatrices.add(it.matrix());
        }
        if ((!state.quads.isEmpty() || !state.items.isEmpty() || !state.blocks.isEmpty()) && DRAWN.add(name))
            LegacyBridgeMod.LOG.info("legacy entity renderer {} draws {} quads and {} items for {}", name, state.quads.size(), state.items.size(), l.getClass().getName());
    }

    /** Quads a legacy renderer drew (LegacyWorldRender), by their texture. */
    static void submitQuads(List<LegacyWorldRender.Quad> drawn, PoseStack pose, SubmitNodeCollector collector, int entityLight) {
        submitQuads(drawn, pose, collector, entityLight, OverlayTexture.NO_OVERLAY);
    }

    /** How the game draws a quad: opaque, see-through, light added, or without shading by direction (GL lighting off: health bars, icons). */
    private enum Look { CUTOUT, TRANSLUCENT, ADDITIVE, UNLIT }

    private static void submitQuads(List<LegacyWorldRender.Quad> drawn, PoseStack pose, SubmitNodeCollector collector, int entityLight, int overlay) {
        java.util.Map<java.util.Map.Entry<String, Look>, List<LegacyWorldRender.Quad>> byTexture = new java.util.LinkedHashMap<>();
        for (var q : drawn) {
            if (q.through() && q.blend() && q.texture().equals(legacybridge.facade.client.LegacyRender.WHITE)) { backdrop(q, pose, collector, entityLight); continue; }
            byTexture.computeIfAbsent(java.util.Map.entry(q.texture(), q.additive() ? Look.ADDITIVE : q.unlit() ? Look.UNLIT : q.blend() ? Look.TRANSLUCENT : Look.CUTOUT), k -> new ArrayList<>()).add(q);
        }
        byTexture.forEach((key, quads) -> {
            Identifier id = Identifier.tryParse(key.getKey());
            if (id == null) return;
            var type = switch (key.getValue()) {
                case ADDITIVE -> RenderTypes.energySwirl(id, 0F, 0F);
                case UNLIT -> RenderTypes.text(id);
                case TRANSLUCENT -> RenderTypes.entityTranslucent(id);
                case CUTOUT -> RenderTypes.entityCutout(id);
            };
            boolean unlit = key.getValue() == Look.UNLIT;
            collector.submitCustomGeometry(pose, type, (p, buffer) -> {
                for (var q : quads) {
                    int light = q.light() >= 0 ? q.light() : entityLight;
                    for (int i = 0; i < (unlit ? 8 : 4); i++) { // the unlit type shows front faces only: both windings, one of them is seen
                        int v = i < 4 ? i : 7 - i;
                        buffer.addVertex(p, q.xyz()[v * 3], q.xyz()[v * 3 + 1], q.xyz()[v * 3 + 2])
                                .setColor(unlit && !q.blend() ? q.argb(v) | 0xFF000000 : q.argb(v)).setUv(q.uv()[v * 2], q.uv()[v * 2 + 1])
                                .setOverlay(overlay).setLight(light).setNormal(p, q.nx(), q.ny(), q.nz());
                    }
                }
            });
        });
    }

    /** The dark plate behind a name, drawn with the depth test off: as the game's own, under see-through words. shortcut: a parallelogram in its first corner's colour, seen from its front; other quads with the depth test off hide behind walls */
    private static void backdrop(LegacyWorldRender.Quad q, PoseStack pose, SubmitNodeCollector collector, int light) {
        float[] c = q.xyz();
        pose.pushPose();
        pose.last().pose().mul(new org.joml.Matrix4f( // the unit square onto corners 0 (origin), 3 (x) and 1 (y)
                c[9] - c[0], c[10] - c[1], c[11] - c[2], 0,
                c[3] - c[0], c[4] - c[1], c[5] - c[2], 0,
                0, 0, 0, 0,
                c[0], c[1], c[2], 1));
        collector.submitTextBackground(pose, 0, 0, 1, 1, q.argb(), net.minecraft.client.gui.Font.DisplayMode.SEE_THROUGH, light);
        pose.popPose();
    }

    /** 1.12.2 TransformType -> modern display context (same names but for the hands). */
    private static ItemDisplayContext display(String t) {
        return switch (t) {
            case "GROUND" -> ItemDisplayContext.GROUND;
            case "FIXED" -> ItemDisplayContext.FIXED;
            case "GUI" -> ItemDisplayContext.GUI;
            case "HEAD" -> ItemDisplayContext.HEAD;
            case "THIRD_PERSON_LEFT_HAND" -> ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
            case "THIRD_PERSON_RIGHT_HAND" -> ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
            case "FIRST_PERSON_LEFT_HAND" -> ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
            case "FIRST_PERSON_RIGHT_HAND" -> ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
            default -> ItemDisplayContext.NONE;
        };
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int i = 0; i < state.blocks.size(); i++) {
            float[] m = state.blockMatrices.get(i);
            pose.pushPose();
            pose.mulPose(new org.joml.Matrix4f(m[0], m[4], m[8], m[12], m[1], m[5], m[9], m[13], m[2], m[6], m[10], m[14], m[3], m[7], m[11], m[15]));
            net.minecraft.client.renderer.entity.TntMinecartRenderer.submitWhiteSolidBlock(state.blocks.get(i), pose, collector, state.lightCoords, state.flash, state.outlineColor);
            pose.popPose();
        }
        int overlay = state.hurt ? OverlayTexture.pack(OverlayTexture.u(0F), OverlayTexture.v(true)) : OverlayTexture.NO_OVERLAY;
        for (int i = 0; i < state.items.size(); i++) {
            float[] m = state.itemMatrices.get(i);
            pose.pushPose();
            pose.mulPose(new org.joml.Matrix4f(m[0], m[4], m[8], m[12], m[1], m[5], m[9], m[13], m[2], m[6], m[10], m[14], m[3], m[7], m[11], m[15]));
            state.items.get(i).submit(pose, collector, state.lightCoords, overlay, state.outlineColor);
            pose.popPose();
        }
        submitQuads(state.quads, pose, collector, state.lightCoords, overlay);
        LegacyWorldLast.submitTexts(state.texts, pose, collector, state.lightCoords);
        super.submit(state, pose, collector, camera);
    }
}
