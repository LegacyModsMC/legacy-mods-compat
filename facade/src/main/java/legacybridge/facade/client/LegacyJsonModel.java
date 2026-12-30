package legacybridge.facade.client;

import legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

import java.util.*;

/**
 * A 1.12.2 JSON model as Forge's IModel (ModelLoaderRegistry.getModel for a plain model file), for mod model code that
 * builds on JSON models (IC2's fluid cell overlays its case and window models). Parents are followed for textures and
 * elements; a model under item/generated bakes as its layer textures, front and back; one with elements as its cuboids.
 * shortcut: no element or face rotation, no display transforms; add them when a mod's
 * model code depends on them.
 */
public final class LegacyJsonModel implements legacybridge.v1122.net.minecraftforge.client.model.IModel {
    private final Map<String, String> textures = new LinkedHashMap<>();
    private com.google.gson.JsonArray elements;
    private LegacyArmature armature; // Forge's animations, of the model asked for (not a parent's)
    private boolean generated;
    private legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList overrides = legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList.field_188022_a; // of the model asked for

    private LegacyJsonModel() {}

    /** The model at "ns:path" (path under models/, e.g. "item/cell/fluid_cell_case"), or null if there is none. */
    public static LegacyJsonModel load(ResourceLocation location) {
        var m = new LegacyJsonModel();
        String ns = location.func_110624_b(), path = location.func_110623_a().replaceFirst("^models/", "");
        var moving = json(ns, "armatures/" + path + ".json");
        if (moving != null) m.armature = new LegacyArmature(moving);
        for (int depth = 0; depth < 16 && path != null; depth++) {
            if (path.equals("item/generated") || path.endsWith("builtin/generated")) { m.generated = true; break; }
            var json = read(ns, path);
            if (json == null) return depth == 0 ? null : m;
            if (depth == 0 && json.get("overrides") instanceof com.google.gson.JsonArray list) m.overrides = overrides(list);
            if (json.has("textures")) for (var e : json.getAsJsonObject("textures").entrySet()) m.textures.putIfAbsent(e.getKey(), e.getValue().getAsString());
            if (m.elements == null && json.has("elements")) m.elements = json.getAsJsonArray("elements");
            String parent = json.has("parent") ? json.get("parent").getAsString() : null;
            if (parent == null) break;
            int colon = parent.indexOf(':');
            ns = colon < 0 ? "minecraft" : parent.substring(0, colon);
            path = colon < 0 ? parent : parent.substring(colon + 1);
        }
        return m;
    }

    private static legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList overrides(com.google.gson.JsonArray list) {
        var out = new ArrayList<Object>();
        for (var e : list) {
            var o = e.getAsJsonObject();
            var values = new LinkedHashMap<ResourceLocation, Float>();
            for (var p : o.getAsJsonObject("predicate").entrySet()) values.put(new ResourceLocation(p.getKey()), p.getValue().getAsFloat());
            out.add(new legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverride(new ResourceLocation(o.get("model").getAsString()), values));
        }
        return new legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList(out);
    }

    private static final Map<String, java.util.Optional<IBakedModel>> VARIANTS = new java.util.concurrent.ConcurrentHashMap<>();
    private static int variantsFor;

    /** A block state file's variant ("ns:name#a=x,b=y") as a baked model, or null if there is none. */
    public static IBakedModel variant(legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation at) {
        if (variantsFor != TextureAtlasSprite.legacyBridgeAtlasGeneration) { VARIANTS.clear(); variantsFor = TextureAtlasSprite.legacyBridgeAtlasGeneration; } // the textures moved
        var known = VARIANTS.get(at.toString()); // not computeIfAbsent: a variant may name others
        if (known == null) VARIANTS.put(at.toString(), known = java.util.Optional.ofNullable(bakeVariant(at)));
        return known.orElse(null);
    }

    /** That variant for code that keeps it (Forge's ModelBakeEvent registry), or null: looked up again at each use, as the textures may move after. */
    public static IBakedModel keptVariant(legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation at) {
        if (variant(at) == null) return null;
        return new IBakedModel() {
            private IBakedModel now() { var m = variant(at); return m == null ? LegacyMissingModel.CUBE : m; }
            @Override public List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState s, EnumFacing side, long rand) { return now().func_188616_a(s, side, rand); }
            @Override public boolean func_177555_b() { return now().func_177555_b(); }
            @Override public boolean func_177556_c() { return now().func_177556_c(); }
            @Override public boolean func_188618_c() { return now().func_188618_c(); }
            @Override public TextureAtlasSprite func_177554_e() { return now().func_177554_e(); }
            @Override public legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms func_177552_f() { return now().func_177552_f(); }
            @Override public legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList func_188617_f() { return now().func_188617_f(); }
        };
    }

    private static IBakedModel bakeVariant(legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation at) {
        try {
            var m = legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.getModel(at); // the variant, or the item's own file
            var atlas = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
            return m == null ? null : m.bake(m.getDefaultState(), legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b, t -> atlas.func_110572_b(t.toString()));
        } catch (Exception | LinkageError e) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("model {} failed to load", at, e);
            return null;
        }
    }

    private static com.google.gson.JsonObject read(String ns, String path) { return json(ns, "models/" + path + ".json"); }
    static com.google.gson.JsonObject json(String ns, String file) {
        try (var in = legacybridge.facade.backend.Backend.Holder.get().clientResource(ns, file)) {
            return in == null ? null : com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException | RuntimeException e) {
            return null;
        }
    }

    private String texture(String ref) {
        for (int i = 0; i < 8 && ref != null && ref.startsWith("#"); i++) ref = textures.get(ref.substring(1));
        return ref;
    }

    /** a copy with these textures put in */
    @Override public LegacyJsonModel retexture(com.google.common.collect.ImmutableMap with) {
        var m = new LegacyJsonModel();
        m.elements = elements; m.armature = armature; m.generated = generated; m.overrides = overrides;
        m.textures.putAll(textures);
        m.textures.putAll(with);
        return m;
    }
    @Override public java.util.Optional getClip(String name) { return armature == null ? java.util.Optional.empty() : armature.clip(name); }
    @Override public Collection getDependencies() { return List.of(); }
    @Override public Collection getTextures() {
        var out = new ArrayList<ResourceLocation>();
        for (String t : textures.values()) if (!t.startsWith("#")) out.add(new ResourceLocation(t));
        return out;
    }
    @Override public legacybridge.v1122.net.minecraftforge.common.model.IModelState getDefaultState() { return new legacybridge.v1122.net.minecraftforge.common.model.IModelState() {}; }

    @Override
    public IBakedModel bake(legacybridge.v1122.net.minecraftforge.common.model.IModelState state, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format, java.util.function.Function getter) {
        List<BakedQuad> general = new ArrayList<>();
        Map<EnumFacing, List<BakedQuad>> faces = new EnumMap<>(EnumFacing.class);
        for (EnumFacing f : EnumFacing.values()) faces.put(f, new ArrayList<>());
        TextureAtlasSprite particle = null;
        if (generated) {
            for (int layer = 0; textures.containsKey("layer" + layer); layer++) {
                var sprite = sprite(getter, texture(textures.get("layer" + layer)));
                if (sprite == null) continue;
                if (particle == null) particle = sprite;
                general.addAll(legacybridge.v1122.net.minecraftforge.client.model.ItemLayerModel.getQuadsForSprite(layer, sprite, format, java.util.Optional.empty()));
            }
        } else if (elements != null) {
            var whole = state == null ? java.util.Optional.empty() : state.apply(java.util.Optional.empty());
            var all = whole.isPresent() ? legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation.blockCenterToCorner((legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation) whole.get()).getMatrix() : null;
            int box = -1;
            for (var el : elements) {
                box++;
                var o = el.getAsJsonObject();
                var place = armature == null ? null : armature.place(state, box);
                if (all != null) { var m = new javax.vecmath.Matrix4f(all); if (place != null) m.mul(place); place = m; }
                var turn = turn(o);
                if (turn != null) { if (place == null) place = turn; else place.mul(turn); }
                float[] from = vec(o.getAsJsonArray("from")), to = vec(o.getAsJsonArray("to"));
                if (!o.has("faces")) continue;
                for (var fe : o.getAsJsonObject("faces").entrySet()) {
                    EnumFacing face = EnumFacing.func_176739_a(fe.getKey());
                    var fo = fe.getValue().getAsJsonObject();
                    var sprite = sprite(getter, texture(fo.has("texture") ? fo.get("texture").getAsString() : null));
                    if (face == null || sprite == null) continue;
                    if (particle == null) particle = sprite;
                    float[] uv = fo.has("uv") ? vec(fo.getAsJsonArray("uv")) : defaultUv(face, from, to);
                    int tint = fo.has("tintindex") ? fo.get("tintindex").getAsInt() : -1;
                    var q = quad(new float[] {from[0] / 16, from[1] / 16, from[2] / 16, to[0] / 16, to[1] / 16, to[2] / 16}, face, sprite, uv, tint, format);
                    if (place != null) q = moved(q, place);
                    if (fo.has("cullface") && (place == null || place.equals(STILL))) { var cull = EnumFacing.func_176739_a(fo.get("cullface").getAsString()); (cull == null ? general : faces.get(cull)).add(q); }
                    else general.add(q);
                }
            }
        }
        var p = particle != null ? particle : textures.containsKey("particle") ? sprite(getter, texture("#particle")) : null;
        return new IBakedModel() {
            @Override public List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState s, EnumFacing side, long rand) { return side == null ? general : faces.get(side); }
            @Override public boolean func_177555_b() { return !generated; }
            @Override public boolean func_177556_c() { return !generated; }
            @Override public boolean func_188618_c() { return false; }
            @Override public TextureAtlasSprite func_177554_e() { return p; }
            @Override public legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList func_188617_f() { return overrides; }
        };
    }

    private static TextureAtlasSprite sprite(java.util.function.Function getter, String name) {
        return name == null || name.startsWith("#") ? null : (TextureAtlasSprite) getter.apply(new ResourceLocation(name));
    }

    static javax.vecmath.Matrix4f still() { return new javax.vecmath.Matrix4f(STILL); }
    private static final javax.vecmath.Matrix4f STILL = new javax.vecmath.Matrix4f(1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1);

    /** A box's own "rotation" (about a point, one axis, maybe stretched to fill the block again), or null. */
    private static javax.vecmath.Matrix4f turn(com.google.gson.JsonObject box) {
        if (!(box.get("rotation") instanceof com.google.gson.JsonObject r)) return null;
        float[] at = vec(r.getAsJsonArray("origin"));
        double angle = Math.toRadians(r.get("angle").getAsFloat());
        String axis = r.get("axis").getAsString();
        float by = r.has("rescale") && r.get("rescale").getAsBoolean() ? (float) (1 / Math.cos(angle)) : 1;
        var out = new javax.vecmath.Matrix4f(STILL);
        out.setTranslation(new javax.vecmath.Vector3f(at[0] / 16, at[1] / 16, at[2] / 16));
        var turn = new javax.vecmath.Matrix4f(STILL);
        switch (axis) { case "x" -> turn.rotX((float) angle); case "y" -> turn.rotY((float) angle); default -> turn.rotZ((float) angle); }
        out.mul(turn);
        out.mul(new javax.vecmath.Matrix4f(axis.equals("x") ? 1 : by, 0, 0, 0, 0, axis.equals("y") ? 1 : by, 0, 0, 0, 0, axis.equals("z") ? 1 : by, 0, 0, 0, 0, 1));
        var back = new javax.vecmath.Matrix4f(STILL);
        back.setTranslation(new javax.vecmath.Vector3f(-at[0] / 16, -at[1] / 16, -at[2] / 16));
        out.mul(back);
        return out;
    }

    static BakedQuad moved(BakedQuad q, javax.vecmath.Matrix4f by) {
        int[] d = q.func_178209_a().clone();
        for (int v = 0; v < d.length; v += d.length / 4) {
            var p = new javax.vecmath.Point3f(Float.intBitsToFloat(d[v]), Float.intBitsToFloat(d[v + 1]), Float.intBitsToFloat(d[v + 2]));
            by.transform(p);
            d[v] = Float.floatToRawIntBits(p.x); d[v + 1] = Float.floatToRawIntBits(p.y); d[v + 2] = Float.floatToRawIntBits(p.z);
        }
        return new BakedQuad(d, q.func_178211_c(), moved(q.func_178210_d(), by), q.func_187508_a(), q.shouldApplyDiffuseLighting(), q.getFormat());
    }
    static EnumFacing moved(EnumFacing f, javax.vecmath.Matrix4f by) {
        if (f == null) return null;
        var n = f.func_176730_m();
        var to = new javax.vecmath.Vector3f(n.func_177958_n(), n.func_177956_o(), n.func_177952_p());
        by.transform(to);
        return EnumFacing.func_176737_a(to.x, to.y, to.z);
    }

    static float[] vec(com.google.gson.JsonArray a) {
        float[] v = new float[a.size()];
        for (int i = 0; i < v.length; i++) v[i] = a.get(i).getAsFloat();
        return v;
    }

    private static float[] defaultUv(EnumFacing f, float[] from, float[] to) {
        return switch (f) {
            case DOWN, UP -> new float[] {from[0], from[2], to[0], to[2]};
            case NORTH, SOUTH -> new float[] {from[0], 16 - to[1], to[0], 16 - from[1]};
            default -> new float[] {from[2], 16 - to[1], to[2], 16 - from[1]};
        };
    }

    /** One face of the box {x0 y0 z0 x1 y1 z1} (0..1), corners counter-clockwise from the face's top-left, in 1.12.2's ITEM vertex layout (7 ints per vertex). */
    static BakedQuad quad(float[] b, EnumFacing face, TextureAtlasSprite s, float[] uv, int tint, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format) {
        float x0 = b[0], y0 = b[1], z0 = b[2], x1 = b[3], y1 = b[4], z1 = b[5];
        float[][] c = switch (face) {
            case DOWN -> new float[][] {{x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}};
            case UP -> new float[][] {{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}};
            case NORTH -> new float[][] {{x1, y1, z0}, {x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}};
            case SOUTH -> new float[][] {{x0, y1, z1}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}};
            case WEST -> new float[][] {{x0, y1, z0}, {x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}};
            case EAST -> new float[][] {{x1, y1, z1}, {x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}};
        };
        float[][] t = {{uv[0], uv[1]}, {uv[0], uv[3]}, {uv[2], uv[3]}, {uv[2], uv[1]}};
        int[] d = new int[28];
        for (int v = 0; v < 4; v++) {
            d[v * 7] = Float.floatToRawIntBits(c[v][0]);
            d[v * 7 + 1] = Float.floatToRawIntBits(c[v][1]);
            d[v * 7 + 2] = Float.floatToRawIntBits(c[v][2]);
            d[v * 7 + 3] = -1;
            d[v * 7 + 4] = Float.floatToRawIntBits(s.func_94214_a(t[v][0]));
            d[v * 7 + 5] = Float.floatToRawIntBits(s.func_94207_b(t[v][1]));
        }
        return new BakedQuad(d, tint, face, s, true, format);
    }
}
