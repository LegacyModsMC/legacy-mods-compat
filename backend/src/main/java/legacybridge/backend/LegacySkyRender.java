package legacybridge.backend;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Function;
import legacybridge.facade.client.LegacyRender;
import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.net.minecraft.world.WorldProvider;
import legacybridge.v1122.net.minecraftforge.client.IRenderHandler;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.CustomCloudsRenderer;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.CustomWeatherEffectRenderer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

/**
 * Client: a mod dimension's own sky, cloud and weather renderer (1.12.2 WorldProvider.getSkyRenderer and friends, GL calls in an
 * IRenderHandler), in 26.3's passes for them. The handler draws into LegacyWorldRender from the camera, as in 1.12.2; the quads go
 * out in the order drawn (the sky has no depth: later covers earlier). A provider without a handler leaves the game's own.
 * shortcut: quads only (no items or strings), only in mod dimensions, and with "improved transparency" on the game's own clouds
 * and rain are drawn (26.3 wants another pipeline for that); add when a mod needs it.
 */
final class LegacySkyRender implements CustomSkyboxRenderer, CustomCloudsRenderer, CustomWeatherEffectRenderer {
    static final Identifier ID = Identifier.fromNamespaceAndPath("legacybridge", "legacy_sky");
    static final LegacySkyRender INSTANCE = new LegacySkyRender();
    /** By blend (none, see-through, additive), then fogged, then tested against the world's depth (clouds, rain). */
    private static final RenderPipeline[] PIPELINES = pipelines();
    private static final java.util.Set<Object> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    /** How many quads the last sky had (LegacyShowcaseMystcraft logs it). */
    static int skyQuads;

    private Batch clouds, weather;

    private record Run(String texture, int blend, boolean fog, int first, int count) {}
    private record Batch(GpuBuffer vertices, int quads, List<Run> runs) implements AutoCloseable {
        @Override public void close() { vertices.close(); }
    }

    private static int index(int blend, boolean fog, boolean depth) { return blend + (fog ? 3 : 0) + (depth ? 6 : 0); }

    private static RenderPipeline[] pipelines() {
        var out = new RenderPipeline[12];
        var blends = new ColorTargetState[] {ColorTargetState.DEFAULT, new ColorTargetState(BlendFunction.TRANSLUCENT), new ColorTargetState(BlendFunction.OVERLAY)};
        for (int blend = 0; blend < 3; blend++) for (boolean fog : new boolean[] {false, true}) for (boolean depth : new boolean[] {false, true}) {
            String name = "pipeline/legacy_sky_" + blend + (fog ? "_fog" : "") + (depth ? "_depth" : "");
            var shader = fog ? Identifier.fromNamespaceAndPath("legacybridge", "core/legacy_sky") : Identifier.withDefaultNamespace("core/position_tex_color");
            var b = RenderPipeline.builder(fog ? RenderPipelines.MATRICES_FOG_SNIPPET : RenderPipelines.GLOBALS_SNIPPET);
            if (!fog) b.withBindGroupLayout(BindGroupLayouts.PROJECTION).withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS);
            b.withLocation(Identifier.fromNamespaceAndPath("legacybridge", name)).withVertexShader(shader).withFragmentShader(shader)
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER0).withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS).withColorTargetState(blends[blend]).withCull(false);
            if (depth) b.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
            out[index(blend, fog, depth)] = b.build();
        }
        return out;
    }

    static void registerPipelines(net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent e) {
        for (var p : PIPELINES) e.registerPipeline(p);
    }

    static void register(net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent e) {
        e.registerSkyboxRenderer(ID, INSTANCE);
        e.registerCloudRenderer(ID, INSTANCE);
        e.registerWeatherEffectRenderer(ID, INSTANCE);
    }

    /** What the level's own handler draws this frame; null when its provider has none (or it draws nothing). */
    private static Batch capture(Function<WorldProvider, IRenderHandler> which, boolean fogged) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        var world = LegacyWorlds.get(level);
        IRenderHandler handler = null;
        List<LegacyWorldRender.Quad> quads = List.of();
        try {
            handler = which.apply(world.field_73011_w);
            if (handler == null || !(world instanceof legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient client)) return null;
            var gui = NeoForgeBackend.guiDraw;
            NeoForgeBackend.guiDraw = LegacyWorldLast.FONT;
            LegacyWorldRender.begin();
            try {
                handler.render(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false), client, legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x());
            } finally {
                quads = LegacyWorldRender.end();
                NeoForgeBackend.guiDraw = gui;
                LegacyRender.noFog = false;
            }
        } catch (RuntimeException | LinkageError x) {
            if (FAILED.add(handler == null ? world.field_73011_w.getClass() : handler.getClass())) LegacyBridgeMod.LOG.error("legacy sky renderer {} failed (logged once)", handler, x);
        }
        return quads.isEmpty() ? null : upload(quads, fogged);
    }

    private static Batch upload(List<LegacyWorldRender.Quad> quads, boolean fogged) {
        var runs = new ArrayList<Run>();
        var textures = Minecraft.getInstance().getTextureManager();
        try (var bytes = new ByteBufferBuilder(quads.size() * 4 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
            var out = new BufferBuilder(bytes, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            int at = 0;
            for (var q : quads) {
                var id = Identifier.tryParse(q.texture());
                if (id == null) continue;
                for (int v = 0; v < 4; v++) out.addVertex(q.xyz()[v * 3], q.xyz()[v * 3 + 1], q.xyz()[v * 3 + 2]).setUv(q.uv()[v * 2], q.uv()[v * 2 + 1]).setColor(q.argb(v));
                int blend = q.additive() ? 2 : q.blend() ? 1 : 0;
                boolean fog = fogged && q.fog();
                var last = runs.isEmpty() ? null : runs.getLast();
                if (last != null && last.texture().equals(q.texture()) && last.blend() == blend && last.fog() == fog) runs.set(runs.size() - 1, new Run(last.texture(), blend, fog, last.first(), last.count() + 1));
                else {
                    textures.getTexture(id); // loaded now: a render pass can't upload
                    runs.add(new Run(q.texture(), blend, fog, at, 1));
                }
                at++;
            }
            if (at == 0) return null;
            RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS).getBuffer(at * 6); // grown now: a render pass can't
            try (MeshData mesh = out.buildOrThrow()) {
                return new Batch(RenderSystem.getDevice().createBuffer(() -> "Legacy sky", 32, mesh.vertexBuffer()), at, runs);
            }
        }
    }

    private static void draw(Batch batch, RenderPass pass, boolean depth) {
        var transforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), new Vector4f(1, 1, 1, 1));
        var textures = Minecraft.getInstance().getTextureManager();
        // the game's shared index buffer, asked for now: it is replaced (and the old one closed) when anything needs a longer one
        var sequence = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        var indices = sequence.getBuffer(batch.quads() * 6);
        for (var run : batch.runs()) {
            var texture = textures.getTexture(Identifier.parse(run.texture()));
            pass.setPipeline(RenderSystem.getCompiledPipeline(PIPELINES[index(run.blend(), run.fog(), depth)]));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setUniform("Sampler0", texture.getTextureView(), texture.getSampler());
            pass.setVertexBuffer(0, batch.vertices().slice());
            pass.setIndexBuffer(indices, sequence.type());
            pass.drawIndexed(run.count() * 6, 1, 0, run.first() * 4, 0);
        }
    }

    @Override
    public boolean renderSky(LevelRenderState level, SkyRenderState sky, Matrix4fc modelViewMatrix, GpuBufferSlice skyFog) {
        try (var batch = capture(WorldProvider::getSkyRenderer, true)) {
            if (batch == null) return false;
            skyQuads = batch.runs().stream().mapToInt(Run::count).sum();
            var target = Minecraft.getInstance().gameRenderer.mainRenderTarget();
            RenderSystem.setShaderFog(skyFog);
            try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Legacy sky", target.getColorTextureView(), Optional.empty(), target.getDepthTextureView(), OptionalDouble.empty())) {
                draw(batch, pass, false);
            }
            return true;
        }
    }

    @Override
    public void prepare(LevelRenderState level, Vec3 camera, CloudStatus status, int colour, float height, int range, Matrix4fc modelViewMatrix) {
        if (clouds != null) clouds.close();
        clouds = capture(WorldProvider::getCloudRenderer, false);
    }

    @Override
    public boolean renderClouds(LevelRenderState level, CloudStatus status, Matrix4fc modelViewMatrix, RenderPass pass) {
        if (clouds == null) return false;
        draw(clouds, pass, true);
        return true;
    }

    @Override
    public void prepare(LevelRenderState level, WeatherRenderState state, Vec3 camera) {
        if (weather != null) weather.close();
        weather = capture(WorldProvider::getWeatherRenderer, false);
    }

    @Override
    public boolean renderSnowAndRain(LevelRenderState level, WeatherRenderState state, Vec3 camera, RenderPass pass) {
        if (weather == null) return false;
        draw(weather, pass, true);
        return true;
    }
}
