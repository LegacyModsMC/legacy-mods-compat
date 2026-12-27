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
 * shortcut: no edge quads for flat items, no element or face rotation, no display transforms; add them when a mod's
 * model code depends on them.
 */
public final class LegacyJsonModel implements legacybridge.v1122.net.minecraftforge.client.model.IModel {
    private final Map<String, String> textures = new LinkedHashMap<>();
    private com.google.gson.JsonArray elements;
    private boolean generated;

    private LegacyJsonModel() {}

    /** The model at "ns:path" (path under models/, e.g. "item/cell/fluid_cell_case"), or null if there is none. */
    public static LegacyJsonModel load(ResourceLocation location) {
        var m = new LegacyJsonModel();
        String ns = location.func_110624_b(), path = location.func_110623_a().replaceFirst("^models/", "");
        for (int depth = 0; depth < 16 && path != null; depth++) {
            if (path.equals("item/generated") || path.equals("builtin/generated")) { m.generated = true; break; }
            var json = read(ns, path);
            if (json == null) return depth == 0 ? null : m;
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

    private static final Map<String, java.util.Optional<IBakedModel>> VARIANTS = new java.util.concurrent.ConcurrentHashMap<>();
    private static int variantsFor;

    /**
     * A Forge block state's variant ("ns:name#a=x,b=y") as a baked model, or null: its default model and textures, then each property's.
     * shortcut: no rotations or submodels, and only Forge's format; add when a mod asks the model manager for such a one.
     */
    public static IBakedModel variant(legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation at) {
        if (variantsFor != TextureAtlasSprite.legacyBridgeAtlasGeneration) { VARIANTS.clear(); variantsFor = TextureAtlasSprite.legacyBridgeAtlasGeneration; } // the textures moved
        return VARIANTS.computeIfAbsent(at.toString(), k -> java.util.Optional.ofNullable(bakeVariant(at))).orElse(null);
    }

    private static IBakedModel bakeVariant(legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation at) {
        var root = json(at.func_110624_b(), "blockstates/" + at.func_110623_a() + ".json");
        if (root == null || !root.has("forge_marker") || !root.has("variants")) return null;
        String model = null;
        var textures = new LinkedHashMap<String, String>();
        var parts = new ArrayList<com.google.gson.JsonElement>();
        parts.add(root.get("defaults"));
        for (String kv : at.func_177518_c().split(",")) {
            int eq = kv.indexOf('=');
            if (eq < 0 || !(root.getAsJsonObject("variants").get(kv.substring(0, eq)) instanceof com.google.gson.JsonObject values) || !values.has(kv.substring(eq + 1))) return null;
            parts.add(values.get(kv.substring(eq + 1)));
        }
        for (var part : parts) {
            if (!(part instanceof com.google.gson.JsonObject o)) continue;
            if (o.has("model")) model = o.get("model").getAsString();
            if (o.has("textures")) for (var e : o.getAsJsonObject("textures").entrySet()) textures.put(e.getKey(), e.getValue().getAsString());
        }
        if (model == null) return null;
        int colon = model.indexOf(':');
        var m = load(new ResourceLocation(colon < 0 ? "minecraft" : model.substring(0, colon), "block/" + model.substring(colon + 1)));
        if (m == null) return null;
        m.textures.putAll(textures);
        var atlas = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
        return m.bake(null, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b, t -> atlas.func_110572_b(t.toString()));
    }

    private static com.google.gson.JsonObject read(String ns, String path) { return json(ns, "models/" + path + ".json"); }
    private static com.google.gson.JsonObject json(String ns, String file) {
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
                general.add(quad(new float[] {0, 0, 8.5F / 16, 1, 1, 8.5F / 16}, EnumFacing.SOUTH, sprite, new float[] {0, 0, 16, 16}, layer, format));
                general.add(quad(new float[] {0, 0, 7.5F / 16, 1, 1, 7.5F / 16}, EnumFacing.NORTH, sprite, new float[] {16, 0, 0, 16}, layer, format));
            }
        } else if (elements != null) {
            for (var el : elements) {
                var o = el.getAsJsonObject();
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
                    if (fo.has("cullface")) { var cull = EnumFacing.func_176739_a(fo.get("cullface").getAsString()); (cull == null ? general : faces.get(cull)).add(q); }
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
            @Override public legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList func_188617_f() { return legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList.field_188022_a; }
        };
    }

    private static TextureAtlasSprite sprite(java.util.function.Function getter, String name) {
        return name == null || name.startsWith("#") ? null : (TextureAtlasSprite) getter.apply(new ResourceLocation(name));
    }

    private static float[] vec(com.google.gson.JsonArray a) {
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
