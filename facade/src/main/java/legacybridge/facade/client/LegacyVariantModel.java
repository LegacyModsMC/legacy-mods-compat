package legacybridge.facade.client;

import legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation;
import legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite;
import legacybridge.v1122.net.minecraft.util.BlockRenderLayer;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.client.model.IModel;
import legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.vecmath.Matrix4f;
import java.util.*;

/**
 * One variant of a 1.12.2 block state file ("ns:name#a=x,b=y") as Forge's IModel: its model (a mod's own loader is asked first) with the
 * variant's textures and values, turned and moved, and its submodels. For mod code that asks the model manager or names such a variant from
 * another model (OpenBlocks' tank frame).
 * shortcut: no uvlock, no "multipart" files, the first of a random list, and of "transform" only its translation; add when a mod needs more.
 */
public final class LegacyVariantModel implements IModel {
    private record Part(IModel model, Matrix4f place) {}
    private final List<Part> parts;
    private LegacyVariantModel(List<Part> parts) { this.parts = parts; }

    /** The variant's model, or null if the file or the variant isn't there. */
    public static LegacyVariantModel load(ModelResourceLocation at) throws Exception {
        var root = LegacyJsonModel.json(at.func_110624_b(), "blockstates/" + at.func_110623_a() + ".json");
        if (root == null || !(root.get("variants") instanceof JsonObject variants)) return null;
        var from = new ArrayList<JsonElement>();
        from.add(root.get("defaults"));
        String variant = at.func_177518_c();
        var whole = variants.get(variant);
        // Forge: an object is a property's values when its first value is an object, else a variant spelled out
        if (whole != null && (!(whole instanceof JsonObject o) || o.isEmpty() || !(o.entrySet().iterator().next().getValue() instanceof JsonObject))) from.add(whole);
        else for (String kv : variant.split(",")) {
            int eq = kv.indexOf('=');
            if (eq < 0 || !(variants.get(kv.substring(0, eq)) instanceof JsonObject values) || !values.has(kv.substring(eq + 1))) return null;
            from.add(values.get(kv.substring(eq + 1)));
        }
        var main = new JsonObject();
        var subs = new LinkedHashMap<String, JsonObject>();
        for (var part : from) if (first(part) instanceof JsonObject o) {
            merge(main, o);
            var sub = o.get("submodel");
            if (sub instanceof JsonObject named) named.entrySet().forEach(e -> { if (first(e.getValue()) instanceof JsonObject s) merge(subs.computeIfAbsent(e.getKey(), k -> new JsonObject()), s); else subs.remove(e.getKey()); });
            else if (sub != null && sub.isJsonPrimitive()) { var s = new JsonObject(); s.add("model", sub); subs.put(sub.getAsString(), s); }
        }
        var parts = new ArrayList<Part>();
        if (main.has("model")) parts.add(part(main));
        for (var s : subs.values()) if (s.has("model")) {
            var all = new JsonObject();
            if (main.has("textures")) all.add("textures", main.getAsJsonObject("textures").deepCopy()); // a submodel starts from its parent's textures
            merge(all, s);
            parts.add(part(all));
        }
        return parts.isEmpty() ? null : new LegacyVariantModel(parts);
    }

    private static JsonElement first(JsonElement e) { return e != null && e.isJsonArray() && !e.getAsJsonArray().isEmpty() ? e.getAsJsonArray().get(0) : e; }

    private static void merge(JsonObject into, JsonObject o) {
        for (String k : new String[] {"model", "x", "y", "transform"}) if (o.has(k)) into.add(k, o.get(k));
        for (String k : new String[] {"textures", "custom"}) if (o.get(k) instanceof JsonObject m) {
            if (!into.has(k)) into.add(k, new JsonObject());
            m.entrySet().forEach(e -> into.getAsJsonObject(k).add(e.getKey(), e.getValue()));
        }
    }

    private static Part part(JsonObject o) throws Exception {
        String name = o.get("model").getAsString();
        IModel model;
        if (name.contains("#")) model = ModelLoaderRegistry.getModelOrMissing(new ModelResourceLocation(name));
        else {
            var rl = new ResourceLocation(name);
            model = ModelLoaderRegistry.getModelOrMissing(rl.func_110623_a().startsWith("builtin/") ? rl : new ResourceLocation(rl.func_110624_b(), "block/" + rl.func_110623_a()));
        }
        model = model.process(strings(o, "custom")).retexture(strings(o, "textures"));
        var place = LegacyJsonModel.still();
        if (o.get("transform") instanceof JsonObject t && t.has("translation")) {
            float[] by = LegacyJsonModel.vec(t.getAsJsonArray("translation"));
            place.setTranslation(new javax.vecmath.Vector3f(by[0], by[1], by[2]));
        }
        place.mul(turned(degrees(o, "x"), degrees(o, "y")));
        return new Part(model, place);
    }
    private static int degrees(JsonObject o, String k) { return o.has(k) ? o.get(k).getAsInt() : 0; }

    /** ModelRotation: about the block's middle, x first, each clockwise as seen from the axis' positive end. */
    private static Matrix4f turned(int x, int y) {
        var middle = LegacyJsonModel.still(); middle.setTranslation(new javax.vecmath.Vector3f(0.5F, 0.5F, 0.5F));
        var about = new Matrix4f(); about.rotY((float) Math.toRadians(-y)); middle.mul(about);
        about.rotX((float) Math.toRadians(-x)); middle.mul(about);
        var back = LegacyJsonModel.still(); back.setTranslation(new javax.vecmath.Vector3f(-0.5F, -0.5F, -0.5F));
        middle.mul(back);
        return middle;
    }

    /** Forge's strings: a texture's name, a custom value as its JSON text. */
    private static ImmutableMap<String, String> strings(JsonObject o, String kind) {
        var out = ImmutableMap.<String, String>builder();
        if (o.get(kind) instanceof JsonObject m) m.entrySet().forEach(e -> { if (!e.getValue().isJsonNull()) out.put(e.getKey(), kind.equals("textures") ? e.getValue().getAsString() : e.getValue().toString()); });
        return out.build();
    }

    private LegacyVariantModel each(java.util.function.UnaryOperator<IModel> f) { return new LegacyVariantModel(parts.stream().map(p -> new Part(f.apply(p.model), p.place)).toList()); }
    @Override public IModel retexture(ImmutableMap with) { return each(m -> m.retexture(with)); }
    @Override public IModel process(ImmutableMap with) { return each(m -> m.process(with)); }
    @Override public Collection getTextures() { var out = new LinkedHashSet<Object>(); for (var p : parts) out.addAll(p.model.getTextures()); return out; }
    @Override public Collection getDependencies() { var out = new LinkedHashSet<Object>(); for (var p : parts) out.addAll(p.model.getDependencies()); return out; }
    @Override public Optional getClip(String name) { return parts.get(0).model.getClip(name); }
    @Override public legacybridge.v1122.net.minecraftforge.common.model.IModelState getDefaultState() { return parts.get(0).model.getDefaultState(); }

    @Override public IBakedModel bake(legacybridge.v1122.net.minecraftforge.common.model.IModelState state, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format, java.util.function.Function getter) {
        var baked = new ArrayList<IBakedModel>();
        for (var p : parts) {
            p.model.getTextures(); // 1.12.2 asked for these before baking; some models fill their tables there
            var m = p.model.bake(state, format, getter);
            baked.add(p.place.equals(LegacyJsonModel.still()) ? m : new Placed(m, p.place));
        }
        return baked.size() == 1 ? baked.get(0) : new Joined(baked.get(0), (s, side, rand) -> baked);
    }

    private interface Pick { List<IBakedModel> of(legacybridge.v1122.net.minecraft.block.state.IBlockState state, EnumFacing side, long rand); }

    /** Several models drawn as one; all but the quads is the first one's. */
    private static class Joined implements IBakedModel {
        final IBakedModel main; private final Pick pick;
        Joined(IBakedModel main, Pick pick) { this.main = main; this.pick = pick; }
        @Override public List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, EnumFacing side, long rand) {
            var out = new ArrayList<Object>();
            for (var m : pick.of(state, side, rand)) out.addAll(m.func_188616_a(state, side, rand));
            return out;
        }
        @Override public boolean func_177555_b() { return main.func_177555_b(); }
        @Override public boolean func_177556_c() { return main.func_177556_c(); }
        @Override public boolean func_188618_c() { return main.func_188618_c(); }
        @Override public TextureAtlasSprite func_177554_e() { return main.func_177554_e(); }
        @Override public legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms func_177552_f() { return main.func_177552_f(); }
        @Override public legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList func_188617_f() { return main.func_188617_f(); }
    }

    /** A model turned and moved as its variant says; its quads may differ per state, so they are placed when asked for. */
    private static final class Placed extends Joined {
        private final Matrix4f place;
        private final Map<EnumFacing, EnumFacing> before = new EnumMap<>(EnumFacing.class); // where a side of the block was before the turn
        Placed(IBakedModel main, Matrix4f place) {
            super(main, null);
            this.place = place;
            for (var f : EnumFacing.values()) before.put(LegacyJsonModel.moved(f, place), f);
        }
        @Override public List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, EnumFacing side, long rand) {
            var out = new ArrayList<Object>();
            for (Object q : main.func_188616_a(state, side == null ? null : before.get(side), rand)) out.add(LegacyJsonModel.moved((BakedQuad) q, place));
            return out;
        }
    }

    /** Forge's built-in "forge:multi-layer": a model per render layer, given as custom values ("Solid": "ns:name#variant"). */
    public static final class MultiLayer implements legacybridge.v1122.net.minecraftforge.client.model.ICustomModelLoader, IModel {
        private final Map<BlockRenderLayer, IModel> layers;
        public MultiLayer() { this(Map.of()); }
        private MultiLayer(Map<BlockRenderLayer, IModel> layers) { this.layers = layers; }
        @Override public boolean accepts(ResourceLocation at) { return at.func_110624_b().equals("forge") && at.func_110623_a().endsWith("multi-layer"); }
        @Override public IModel loadModel(ResourceLocation at) { return this; }
        @Override public void func_110549_a(legacybridge.v1122.net.minecraft.client.resources.IResourceManager manager) {}
        @Override public IModel process(ImmutableMap custom) {
            var out = new EnumMap<BlockRenderLayer, IModel>(BlockRenderLayer.class);
            for (var layer : BlockRenderLayer.values()) if (custom.get(layer.toString()) instanceof String name)
                out.put(layer, ModelLoaderRegistry.getModelOrMissing(new ModelResourceLocation(com.google.gson.JsonParser.parseString(name).getAsString())));
            return new MultiLayer(out);
        }
        @Override public Collection getTextures() { var out = new LinkedHashSet<Object>(); for (var m : layers.values()) out.addAll(m.getTextures()); return out; }
        @Override public IBakedModel bake(legacybridge.v1122.net.minecraftforge.common.model.IModelState state, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format, java.util.function.Function getter) {
            if (layers.isEmpty()) return LegacyMissingModel.CUBE;
            var baked = new EnumMap<BlockRenderLayer, IBakedModel>(BlockRenderLayer.class);
            layers.forEach((l, m) -> baked.put(l, m.bake(state, format, getter)));
            return new Joined(baked.values().iterator().next(), (s, side, rand) -> {
                var now = legacybridge.v1122.net.minecraftforge.client.MinecraftForgeClient.getRenderLayer();
                return now == null ? List.copyOf(baked.values()) : baked.containsKey(now) ? List.of(baked.get(now)) : List.of();
            });
        }
    }
}
