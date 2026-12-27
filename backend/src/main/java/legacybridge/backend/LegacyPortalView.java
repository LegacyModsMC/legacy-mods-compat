package legacybridge.backend;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Client: the see-through view of iChunUtil world portals (Portal Gun). 1.12 drew it as a second whole-world render
 * (WorldPortalRenderer + RenderGlobalProxy + GL stencils), which can't be bridged; this is a native 26.3 version.
 * The TESR extract records each portal in view; a frame-graph pass (before the main pass) draws the already compiled
 * chunk meshes from the paired portal's side into a small offscreen target, with an off-axis projection whose near
 * plane is the exit portal (so the wall behind it is clipped and the image maps onto the entry portal with plain UVs);
 * the TESR submit then draws that image as an oval inside the ring.
 * Entities (the player too) and block entities (chests) near the exit are drawn into the same pass by a feature
 * dispatcher of its own (the game's keeps the main frame's vertex data).
 * shortcut: no sky (the fog colour stands for it), particles or portals inside the view; entities within 32 blocks and
 * block entities within 2 chunks of the exit; sections never seen by the player stay missing, fog is measured from the
 * player; widen if players miss them.
 * Turned off by {@code portalSeeThrough=false} in config/legacybridge-client.toml.
 */
final class LegacyPortalView {
    static final net.neoforged.neoforge.common.ModConfigSpec.BooleanValue ENABLED;
    static final net.neoforged.neoforge.common.ModConfigSpec SPEC;
    static {
        var b = new net.neoforged.neoforge.common.ModConfigSpec.Builder();
        ENABLED = b.comment("Show the other side through Portal Gun portals (client-side rendering; off = the ring only)").define("portalSeeThrough", true);
        SPEC = b.build();
    }

    private static final int MAX_VIEWS = 4, TEX_W = 256, TEX_H = 512;

    /** One portal's rectangle: centre, right/up/normal unit vectors (normal points out of the wall), half sizes. */
    record Rect(Vec3 c, Vec3 r, Vec3 u, Vec3 n, double hw, double hh) {
        Vec3 at(double x, double y) { return c.add(r.scale(x)).add(u.scale(y)); }
        boolean facing(Vec3 eye) { return eye.subtract(c).dot(n) > 0.01; }
        net.minecraft.world.phys.AABB box() { return new net.minecraft.world.phys.AABB(at(-hw, -hh), at(hw, hh)).inflate(0.1); }
        /** Entry -> exit: a point in front of this portal comes out in front of {@code to}, turned half round about the up axis. */
        Vec3 map(Vec3 p, Rect to) {
            Vec3 d = p.subtract(c);
            return to.c.add(to.r.scale(-d.dot(r))).add(to.u.scale(d.dot(u))).add(to.n.scale(-d.dot(n)));
        }
    }

    record View(String key, Rect entry, Rect exit) {}

    private static final class Slot {
        final RenderTarget target = new TextureTarget("legacybridge portal view", TEX_W, TEX_H, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
        final ProjectionMatrixBuffer projection = new ProjectionMatrixBuffer("legacybridge portal view");
        final Identifier id;
        boolean drawn; // this frame
        Slot(int i) {
            id = Identifier.fromNamespaceAndPath("legacybridge", "portal_view_" + i);
            Minecraft.getInstance().getTextureManager().register(id, new AbstractTexture() {
                { texture = target.getColorTexture(); textureView = target.getColorTextureView(); sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR); }
                @Override public void close() {} // the target owns the texture
            });
        }
    }

    private static final List<View> wanted = new ArrayList<>(); // filled by the TESR extract this frame
    private static final Map<String, Slot> byKey = new HashMap<>();
    private static final List<Slot> slots = new ArrayList<>();
    private static boolean failed, featuresFailed;
    private static net.minecraft.client.renderer.RenderBuffers buffers;
    private static net.minecraft.client.renderer.feature.FeatureRenderDispatcher features;
    private static final double ENTITY_REACH = 32;
    private static int entitiesDrawn, blockEntitiesDrawn; // the last frame's, for the MP check

    /** From LegacyTesr.extractRenderState (render thread): the views of a portal master tile in sight, empty when off or not a portal. */
    static List<View> extract(Object te) {
        if (failed || !ENABLED.getAsBoolean() || te == null) return List.of();
        List<View> out = new ArrayList<>(2);
        try {
            var field = portalsField(te.getClass());
            if (field == null) return List.of();
            for (Object portal : ((Map<?, ?>) field.get(te)).values()) {
                Object pair = call(portal, "getPair");
                if (pair == null) continue; // the client copy pairs on its first tick, from what the client world has at the pair's spot
                Rect a = rect(portal), b = rect(pair);
                if (a == null || b == null) continue;
                View v = new View(key(a), a, b);
                out.add(v);
                synchronized (wanted) { if (wanted.stream().noneMatch(w -> w.key.equals(v.key))) wanted.add(v); }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            failed = true;
            LegacyBridgeMod.LOG.error("portal see-through off: can't read the portal (logged once)", e);
        }
        return out;
    }

    /** FrameGraphSetupEvent: one pass, before the vanilla ones, that draws every wanted view. */
    static void setupFrame(net.neoforged.neoforge.client.event.FrameGraphSetupEvent e) {
        List<View> views;
        synchronized (wanted) { views = new ArrayList<>(wanted); wanted.clear(); }
        for (Slot s : slots) s.drawn = false;
        byKey.clear();
        entitiesDrawn = blockEntitiesDrawn = 0;
        if (views.isEmpty() || failed) return;
        var cam = e.getCameraState();
        Vec3 eye = cam.pos;
        views.removeIf(v -> !v.entry.facing(eye) || !cam.cullFrustum.isVisible(v.entry.box())); // each view draws the world once more
        views.sort(java.util.Comparator.comparingDouble(v -> v.entry.c.distanceToSqr(eye)));
        if (views.size() > MAX_VIEWS) views = views.subList(0, MAX_VIEWS);
        List<View> todo = views;
        Vector4f fog = new Vector4f(cam.fogData.color.x(), cam.fogData.color.y(), cam.fogData.color.z(), 1F);
        var pass = e.getFrameGrapBuilder().addPass("legacybridge_portal_views");
        pass.disableCulling();
        pass.executes(() -> {
            for (int i = 0; i < todo.size(); i++) {
                while (slots.size() <= i) slots.add(new Slot(slots.size()));
                try {
                    if (draw(todo.get(i), slots.get(i), eye, fog)) byKey.put(todo.get(i).key, slots.get(i));
                } catch (RuntimeException | LinkageError ex) {
                    failed = true;
                    LegacyBridgeMod.LOG.error("portal see-through off: drawing failed (logged once)", ex);
                    return;
                }
            }
            if (buffers != null) buffers.endFrame();
        });
    }

    /** MP check: views drawn in the last frame, and the entities and block entities in them. */
    static int drawnNow() { return byKey.size(); }
    static int entitiesNow() { return entitiesDrawn; }
    static int blockEntitiesNow() { return blockEntitiesDrawn; }

    /** Draws one view into its slot; false if the camera is behind the portal (nothing to see). */
    private static boolean draw(View v, Slot slot, Vec3 eye, Vector4f fog) {
        Rect in = v.entry, out = v.exit;
        if (!in.facing(eye)) return false;
        Vec3 pe = in.map(eye, out);
        Vec3 pa = in.map(in.at(-in.hw, -in.hh), out), pb = in.map(in.at(in.hw, -in.hh), out), pc = in.map(in.at(-in.hw, in.hh), out);
        Vec3 vr = pb.subtract(pa).normalize(), vu = pc.subtract(pa).normalize(), vn = vr.cross(vu).normalize();
        Vec3 va = pa.subtract(pe), vb = pb.subtract(pe), vc = pc.subtract(pe);
        double d = -va.dot(vn); // distance from the virtual eye to the exit plane
        if (d <= 0.01) return false;
        var mc = Minecraft.getInstance();
        float far = mc.options.getEffectiveRenderDistance() * 16F, near = (float) d;
        double l = vr.dot(va), r = vr.dot(vb), b = vu.dot(va), t = vu.dot(vc); // at the near plane (= the portal)
        float k = far / near; // 26.3 uses reversed depth: JOML's frustum sides are at its first z, which is far here
        Matrix4f proj = new Matrix4f().setFrustum((float) l * k, (float) r * k, (float) b * k, (float) t * k, far, near, RenderSystem.getDevice().getDeviceInfo().isZZeroToOne());
        Matrix4f rot = new Matrix4f(
                (float) vr.x, (float) vu.x, (float) vn.x, 0,
                (float) vr.y, (float) vu.y, (float) vn.y, 0,
                (float) vr.z, (float) vu.z, (float) vn.z, 0,
                0, 0, 0, 1);
        // terrain vertices arrive relative to the player's camera: move them to the virtual eye, then turn
        Matrix4f modelView = new Matrix4f(rot).translate((float) (eye.x - pe.x), (float) (eye.y - pe.y), (float) (eye.z - pe.z));

        var lr = mc.levelRenderer;
        var viewArea = lr.viewArea();
        if (viewArea == null) return false;
        FrustumIntersection cull = new FrustumIntersection(new Matrix4f(proj).mul(rot)); // world space relative to pe
        List<SectionRenderDispatcher.RenderSection> sections = new ArrayList<>();
        int reach = Math.min(viewArea.getViewDistance(), 12) * 16;
        var cursor = new BlockPos.MutableBlockPos();
        for (int x = -reach; x <= reach; x += 16)
            for (int z = -reach; z <= reach; z += 16)
                for (int y = viewArea.minY(); y < viewArea.maxY(); y += 16) {
                    var s = viewArea.getRenderSectionAt(cursor.set(pe.x + x, y, pe.z + z));
                    if (s == null) continue;
                    var box = s.getBoundingBox();
                    if (cull.testAab((float) (box.minX - pe.x), (float) (box.minY - pe.y), (float) (box.minZ - pe.z), (float) (box.maxX - pe.x), (float) (box.maxY - pe.y), (float) (box.maxZ - pe.z)))
                        sections.add(s);
                }

        // prepareChunkRenders reads the renderer's visible list: lend it ours, then put the player's back
        var visible = lr.visibleSections();
        var saved = new ArrayList<>(visible);
        net.minecraft.client.renderer.chunk.ChunkSectionsToRender toRender;
        try {
            visible.clear();
            visible.addAll(sections);
            // the same way as the main view: the other one swaps a shared chunk-section buffer the main pass still draws from (crash: "Vertex buffer at slot 1 has been closed")
            toRender = lr.isChunkRenderingUsingMultiDrawIndirect() ? lr.prepareChunkRendersIndirect(modelView, true) : lr.prepareChunkRenders(modelView, true);
        } finally {
            visible.clear();
            visible.addAll(saved);
        }

        var frame = prepareFeatures(out, pe, rot, cull);

        var savedProj = RenderSystem.getProjectionMatrixBuffer();
        var savedType = RenderSystem.getProjectionType();
        RenderSystem.setProjectionMatrix(slot.projection.getBuffer(proj), ProjectionType.PERSPECTIVE);
        try (RenderPass rp = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "legacybridge portal view",
                slot.target.getColorTextureView(), Optional.of(fog), slot.target.getDepthTextureView(), OptionalDouble.of(0.0))) {
            RenderSystem.bindDefaultUniforms(rp);
            var atlas = mc.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getTextureView();
            var sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            toRender.renderGroup(ChunkSectionLayerGroup.OPAQUE, rp, sampler, atlas, false);
            if (frame != null) {
                var stack = RenderSystem.getModelViewStack();
                stack.pushMatrix();
                stack.set(rot); // entities are submitted relative to the virtual eye: only the turn is left
                try { net.minecraft.client.renderer.feature.FeatureRenderDispatcher.renderAllFeatures(rp, frame); }
                finally { stack.popMatrix(); }
            }
            toRender.renderGroup(ChunkSectionLayerGroup.TRANSLUCENT, rp, sampler, atlas, false);
        } finally {
            if (frame != null) frame.close();
            if (savedProj != null) RenderSystem.setProjectionMatrix(savedProj, savedType);
        }
        slot.drawn = true;
        return true;
    }

    /** The entities and block entities in front of the exit portal, ready to draw as seen from the virtual eye; null if it can't. */
    private static net.minecraft.client.renderer.feature.FeatureRenderDispatcher.PreparedFrame prepareFeatures(Rect out, Vec3 pe, Matrix4f rot, FrustumIntersection cull) {
        if (featuresFailed) return null;
        var mc = Minecraft.getInstance();
        try {
            if (features == null) {
                buffers = new net.minecraft.client.renderer.RenderBuffers(1);
                features = new net.minecraft.client.renderer.feature.FeatureRenderDispatcher(buffers, mc.getModelManager(), mc.getAtlasManager(), mc.font, mc.gameRenderer.gameRenderState());
            }
            var storage = new net.minecraft.client.renderer.SubmitNodeStorage();
            var camera = new net.minecraft.client.renderer.state.level.CameraRenderState();
            camera.pos = pe;
            camera.blockPos = BlockPos.containing(pe);
            camera.viewRotationMatrix = rot;
            camera.orientation = rot.getNormalizedRotation(new org.joml.Quaternionf()).conjugate(); // name tags and item sprites face the virtual eye
            camera.initialized = true;
            float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            var entities = mc.getEntityRenderDispatcher();
            for (var e : mc.level.entitiesForRendering()) {
                if (e.distanceToSqr(out.c) > ENTITY_REACH * ENTITY_REACH) continue;
                var box = e.getBoundingBox();
                if (e.position().subtract(out.c).dot(out.n) < -0.5 || !cull.testAab((float) (box.minX - pe.x), (float) (box.minY - pe.y), (float) (box.minZ - pe.z), (float) (box.maxX - pe.x), (float) (box.maxY - pe.y), (float) (box.maxZ - pe.z))) continue;
                var state = entities.extractEntity(e, partial);
                entities.submit(state, camera, state.x - pe.x, state.y - pe.y, state.z - pe.z, new PoseStack(), storage);
                entitiesDrawn++;
            }
            var blockEntities = mc.getBlockEntityRenderDispatcher();
            int cx = net.minecraft.util.Mth.floor(out.c.x) >> 4, cz = net.minecraft.util.Mth.floor(out.c.z) >> 4;
            for (int x = cx - 2; x <= cx + 2; x++)
                for (int z = cz - 2; z <= cz + 2; z++)
                    for (var be : mc.level.getChunk(x, z).getBlockEntities().values()) {
                        if (be instanceof LegacyBridgeBlockEntity l && l.legacy() != null && portalsField(l.legacy().getClass()) != null) continue; // no portals inside portals
                        var at = be.getBlockPos();
                        if (Vec3.atCenterOf(at).subtract(out.c).dot(out.n) < 0 || !cull.testAab((float) (at.getX() - pe.x), (float) (at.getY() - pe.y), (float) (at.getZ() - pe.z), (float) (at.getX() + 1 - pe.x), (float) (at.getY() + 1 - pe.y), (float) (at.getZ() + 1 - pe.z))) continue;
                        var renderer = blockEntities.getRenderer(be);
                        var state = renderer == null ? null : blockEntities.tryExtractRenderState(be, partial, null, renderer.shouldRenderOffScreen());
                        if (state == null) continue;
                        var pose = new PoseStack();
                        pose.translate(at.getX() - pe.x, at.getY() - pe.y, at.getZ() - pe.z);
                        blockEntities.submit(state, pose, storage, camera);
                        blockEntitiesDrawn++;
                    }
            return features.prepareFrame(storage);
        } catch (RuntimeException | LinkageError e) {
            featuresFailed = true;
            LegacyBridgeMod.LOG.error("portal see-through shows terrain only: entities failed (logged once)", e);
            return null;
        }
    }

    /** From LegacyTesr.submit: the oval of each drawn view, inside the ring. The pose is at the block corner. */
    static void submit(List<View> views, BlockPos at, PoseStack pose, SubmitNodeCollector collector) {
        for (View v : views) {
            Slot slot = byKey.get(v.key);
            if (slot == null || !slot.drawn) continue;
            Rect e = v.entry;
            Vec3 lift = e.n.scale(0.002).subtract(Vec3.atLowerCornerOf(at)); // just off the plane, block-relative
            collector.submitCustomGeometry(pose, RenderTypes.text(slot.id), (p, buf) -> {
                final int seg = 24;
                for (int i = 0; i < seg; i++) { // a fan of degenerate quads (centre, rim i, rim i+1, rim i+1)
                    double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
                    double[][] pts = {{0, 0}, {Math.cos(a0), Math.sin(a0)}, {Math.cos(a1), Math.sin(a1)}, {Math.cos(a1), Math.sin(a1)}};
                    for (double[] q : pts) {
                        Vec3 w = e.at(q[0] * e.hw, q[1] * e.hh).add(lift);
                        // u runs with right, v up: a render target's v 0 is its bottom row (as the game blits its own)
                        buf.addVertex(p, (float) w.x, (float) w.y, (float) w.z).setColor(0xFFFFFFFF)
                                .setUv((float) (q[0] * 0.5 + 0.5), (float) (0.5 + q[1] * 0.5)).setLight(0xF000F0);
                    }
                }
            });
        }
    }

    // --- reading iChunUtil's WorldPortal by name (mod classes, not on the backend's compile path) ---

    private static final Map<Class<?>, java.lang.reflect.Field> PORTALS = new HashMap<>();
    private static final Map<String, Method> METHODS = new HashMap<>();

    private static java.lang.reflect.Field portalsField(Class<?> c) {
        return PORTALS.computeIfAbsent(c, k -> {
            for (Class<?> x = k; x != null; x = x.getSuperclass()) {
                if (!x.getName().equals("me.ichun.mods.portalgun.common.tileentity.TilePortalMaster")) continue;
                try { return x.getField("portals"); } catch (NoSuchFieldException e) { return null; }
            }
            return null;
        });
    }

    private static Object call(Object o, String name) throws ReflectiveOperationException {
        String k = o.getClass().getName() + "#" + name;
        Method m = METHODS.get(k);
        if (m == null) { m = o.getClass().getMethod(name); METHODS.put(k, m); }
        return m.invoke(o);
    }

    private static Vec3 vec(Object facing) {
        var f = (legacybridge.v1122.net.minecraft.util.EnumFacing) facing;
        return new Vec3(f.func_82601_c(), f.func_96559_d(), f.func_82599_e());
    }

    /** The portal's rectangle from its position (the centre of the air cell in front of the wall) moved by its plane offset, and its size. Not getFlatPlane: the client's copy of the pair (read from NBT) has a zero-size one. */
    private static Rect rect(Object portal) throws ReflectiveOperationException {
        Object face = call(portal, "getFaceOn"), up = call(portal, "getUpDir");
        var pos = (legacybridge.v1122.net.minecraft.util.math.Vec3d) call(portal, "getPosition");
        if (face == null || up == null || pos == null) return null;
        Vec3 n = vec(face), u = vec(up);
        if (Math.abs(u.dot(n)) > 0.5) u = new Vec3(0, 1, 0); // a wall portal's upDir is along its face (Portal Gun sets it only for floors/ceilings): its top is up
        Vec3 r = u.cross(n);
        double w = ((Number) call(portal, "getWidth")).doubleValue(), h = ((Number) call(portal, "getHeight")).doubleValue();
        if (w < 0.02 || h < 0.02) return null;
        double off = ((Number) call(portal, "getPlaneOffset")).doubleValue(); // Portal Gun: -0.5, from the air cell's centre back onto the wall
        return new Rect(new Vec3(pos.field_72450_a, pos.field_72448_b, pos.field_72449_c).add(n.scale(off)), r, u, n, w / 2, h / 2);
    }

    private static String key(Rect a) { return a.c.x + "," + a.c.y + "," + a.c.z + "/" + a.n; }
}
