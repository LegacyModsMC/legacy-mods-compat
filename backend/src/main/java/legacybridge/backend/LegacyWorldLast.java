package legacybridge.backend;

import legacybridge.facade.client.LegacyWorldRender;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * Client: Forge's RenderWorldLastEvent, once per frame. BuildCraft draws its connected Land Marks' lasers (MarkerRenderer) and
 * the filler/quarry area boxes there, with a matrix that starts at the camera. The legacy code draws into LegacyWorldRender and
 * the quads go out as modern custom geometry. shortcut: no depth/blend difference from block entities' geometry.
 */
final class LegacyWorldLast {
    /** A handler cancelled the block highlight: the game's outline is left out (from the next frame on). */
    static boolean hideOutline;
    /** Last frame's words in the world and quads on the highlighted block (multiplayer.sh reads them). */
    static java.util.List<String> drawn = java.util.List.of();
    static int highlightQuads;
    /** Measures text, and hands drawn text to LegacyWorldRender: no GUI is behind it. */
    static final LegacyGuiDraw FONT = new LegacyGuiDraw();

    /** Forge's DrawBlockHighlightEvent, with Minecraft.objectMouseOver: aspects on a jar with goggles, ProjectE's transmutation preview. */
    private static boolean highlight(net.minecraft.client.Minecraft mc, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, float pt) {
        var legacy = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        legacy.field_71476_x = target(mc.hitResult);
        legacy.field_147125_j = legacy.field_71476_x == null ? null : legacy.field_71476_x.field_72308_g; // pointedEntity
        legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager.LEGACY_BRIDGE.field_147941_i = legacy.field_147125_j;
        return legacy.field_71476_x != null && !mc.gui.hud.isHidden() && !mc.player.isSpectator()
                && legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.client.event.DrawBlockHighlightEvent(player, legacy.field_71476_x, pt));
    }

    private static legacybridge.v1122.net.minecraft.util.math.RayTraceResult target(net.minecraft.world.phys.HitResult hit) {
        if (hit == null) return null;
        var at = new legacybridge.v1122.net.minecraft.util.math.Vec3d(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
        var types = legacybridge.v1122.net.minecraft.util.math.RayTraceResult.Type.class;
        if (hit instanceof net.minecraft.world.phys.EntityHitResult e && LegacyBridgeEntity.legacyOf(e.getEntity()) instanceof legacybridge.v1122.net.minecraft.entity.Entity le) return new legacybridge.v1122.net.minecraft.util.math.RayTraceResult(le, at);
        var p = net.minecraft.core.BlockPos.containing(hit.getLocation());
        var side = legacybridge.v1122.net.minecraft.util.EnumFacing.UP;
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (hit instanceof net.minecraft.world.phys.BlockHitResult b && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && mc.level != null && mc.getCameraEntity() != null
                && mc.level.getBlockState(b.getBlockPos()).getBlock() instanceof LegacyBridgeBlock lb && lb.ownRayTest()) { // the mod's own result, which says more (which part)
            var from = mc.getCameraEntity().getEyePosition();
            var to = hit.getLocation().add(hit.getLocation().subtract(from).normalize());
            var own = lb.legacy().func_180636_a(lb.legacyState(mc.level.getBlockState(b.getBlockPos())), LegacyWorlds.get(mc.level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(b.getBlockPos().getX(), b.getBlockPos().getY(), b.getBlockPos().getZ()),
                    new legacybridge.v1122.net.minecraft.util.math.Vec3d(from.x, from.y, from.z), new legacybridge.v1122.net.minecraft.util.math.Vec3d(to.x, to.y, to.z));
            if (own != null) return own;
        }
        if (hit instanceof net.minecraft.world.phys.BlockHitResult b) { p = b.getBlockPos(); side = legacybridge.v1122.net.minecraft.util.EnumFacing.values()[b.getDirection().ordinal()]; }
        return new legacybridge.v1122.net.minecraft.util.math.RayTraceResult(Enum.valueOf(types, hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK ? "BLOCK" : "MISS"), at, side, new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
    }

    static void onSubmit(SubmitCustomGeometryEvent e) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        var player = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        if (mc.level == null || player == null) return;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        // the real camera, not getEyePosition: its eye height eases over a few ticks when crouching (the lasers jumped while it caught up)
        var cam = e.getLevelRenderState().cameraRenderState.pos;
        if (cam == null) return;
        var camera = mc.gameRenderer.mainCamera();
        legacybridge.v1122.net.minecraft.client.renderer.ActiveRenderInfo.legacyBridgeCamera(camera.yRot(), camera.xRot());
        var look = camera.forwardVector();
        legacybridge.v1122.net.minecraft.client.particle.Particle.field_190016_K = new legacybridge.v1122.net.minecraft.util.math.Vec3d(look.x(), look.y(), look.z()); // cameraViewDir: a turned particle reads it
        LegacyWorldRender.begin();
        LegacyWorldRender.lightmapOn(false); // 1.12.2 draws these with the lightmap off
        // 1.12's matrix origin is the view entity's interpolated FEET (orientCamera translates -eyeHeight) and legacy code subtracts that same position, so no eye offset
        var feet = mc.getCameraEntity() == null ? cam : mc.getCameraEntity().getPosition(pt);
        LegacyWorldRender.translate(feet.x - cam.x, feet.y - cam.y, feet.z - cam.z);
        var gui = NeoForgeBackend.guiDraw;
        NeoForgeBackend.guiDraw = FONT;
        try {
            LegacyWorldRender.push();
            hideOutline = highlight(mc, player, pt);
            highlightQuads = LegacyWorldRender.count();
            LegacyWorldRender.pop();
            LegacyParticles.Client.shapes(feet, pt); // before it, as in 1.12.2
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.client.event.RenderWorldLastEvent(pt));
        } finally {
            NeoForgeBackend.guiDraw = gui;
            var quads = LegacyWorldRender.end();
            var texts = LegacyWorldRender.texts();
            drawn = texts.stream().map(LegacyWorldRender.Text::s).toList();
            submitTexts(texts, e.getPoseStack(), e.getSubmitNodeCollector(), 15728880);
            if (!quads.isEmpty()) LegacyTesr.submitQuads(quads, e.getPoseStack(), e.getSubmitNodeCollector(), 15728880);
            outlines(mc, e, cam);
            cracks(mc);
        }
    }

    /** Words legacy code drew in the world (also over entities and tile entities). */
    static void submitTexts(java.util.List<LegacyWorldRender.Text> texts, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector collector, int light) {
        for (var t : texts) {
            pose.pushPose();
            pose.last().pose().mul(new org.joml.Matrix4f().setTransposed(t.matrix()));
            collector.submitText(pose, t.x(), t.y(), net.minecraft.network.chat.Component.literal(t.s()).getVisualOrderText(), t.shadow(),
                    t.through() ? net.minecraft.client.gui.Font.DisplayMode.SEE_THROUGH : net.minecraft.client.gui.Font.DisplayMode.NORMAL, light, t.argb(), 0, 0);
            pose.popPose();
        }
    }

    /** RenderGlobal.drawSelectionBox from legacy code: the game's own block outline. */
    private static void outlines(net.minecraft.client.Minecraft mc, SubmitCustomGeometryEvent e, net.minecraft.world.phys.Vec3 cam) {
        var pose = e.getPoseStack();
        float width = mc.gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        for (int[] at : LegacyWorldRender.outlines()) {
            var p = new net.minecraft.core.BlockPos(at[0], at[1], at[2]);
            var shape = mc.level.getBlockState(p).getShape(mc.level, p);
            if (shape.isEmpty()) continue;
            pose.pushPose();
            pose.translate(at[0] - cam.x, at[1] - cam.y, at[2] - cam.z);
            e.getSubmitNodeCollector().submitShapeOutline(pose, shape, net.minecraft.client.renderer.rendertype.RenderTypes.lines(), 0x66000000, width, false);
            pose.popPose();
        }
    }

    /** The cracked places and the made-up breaker id each has in the level. */
    private static final java.util.Map<net.minecraft.core.BlockPos, Integer> CRACKS = new java.util.HashMap<>();
    private static net.minecraft.client.multiplayer.ClientLevel crackedIn;
    private static int breakers;

    private static void cracks(net.minecraft.client.Minecraft mc) {
        if (crackedIn != mc.level) { CRACKS.clear(); crackedIn = mc.level; }
        int stage = mc.gameMode == null || !mc.gameMode.isDestroying() ? -1 : mc.gameMode.getDestroyStage();
        var want = new java.util.HashSet<net.minecraft.core.BlockPos>();
        if (stage >= 0) for (int[] at : LegacyWorldRender.cracks()) want.add(new net.minecraft.core.BlockPos(at[0], at[1], at[2]));
        if (mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) want.remove(hit.getBlockPos()); // the game cracks that one itself
        CRACKS.entrySet().removeIf(c -> {
            if (want.contains(c.getKey())) return false;
            mc.level.destroyBlockProgress(c.getValue(), c.getKey(), -1);
            return true;
        });
        for (var p : want) mc.level.destroyBlockProgress(CRACKS.computeIfAbsent(p, k -> --breakers), p, stage);
    }
}
