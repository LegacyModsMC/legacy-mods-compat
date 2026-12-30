// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemLayerModel implements legacybridge.v1122.net.minecraftforge.client.model.IModel {
    private com.google.common.collect.ImmutableList textures = com.google.common.collect.ImmutableList.of(); // ResourceLocations, one per layer
    private legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList overrides = legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList.field_188022_a;
    public ItemLayerModel(com.google.common.collect.ImmutableList p0) { textures = p0; }
    public java.util.Collection getTextures() { return textures; }
    /** bake: layer i's quads (tint index i), as Forge; the first layer is the particle sprite. shortcut: the model state (offsets, perspectives) is not applied */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel bake(legacybridge.v1122.net.minecraftforge.common.model.IModelState p0, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat p1, java.util.function.Function p2) {
        var quads = new java.util.ArrayList();
        legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite particle = null;
        for (int i = 0; i < textures.size(); i++) {
            var sprite = (legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite) p2.apply(textures.get(i));
            if (particle == null) particle = sprite;
            quads.addAll(getQuadsForSprite(i, sprite, p1, java.util.Optional.empty()));
        }
        final var p = particle;
        return new legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel() {
            @Override public java.util.List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState s, legacybridge.v1122.net.minecraft.util.EnumFacing side, long rand) { return side == null ? quads : java.util.List.of(); }
            @Override public boolean func_177555_b() { return false; }
            @Override public boolean func_177556_c() { return false; }
            @Override public boolean func_188618_c() { return false; }
            @Override public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_177554_e() { return p; }
            @Override public legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList func_188617_f() { return overrides; }
        };
    }
    protected ItemLayerModel() {}
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraftforge.client.model.ItemLayerModel INSTANCE = new ItemLayerModel(com.google.common.collect.ImmutableList.of());
    /** retexture: "layerN" names replace layer N's texture (a name, as in the model JSON) */
    public legacybridge.v1122.net.minecraftforge.client.model.ItemLayerModel retexture(com.google.common.collect.ImmutableMap p0) {
        var b = com.google.common.collect.ImmutableList.builder();
        for (int i = 0; i < textures.size() || p0.containsKey("layer" + i); i++) {
            Object t = p0.get("layer" + i);
            if (t != null) b.add(new legacybridge.v1122.net.minecraft.util.ResourceLocation(t.toString())); else if (i < textures.size()) b.add(textures.get(i));
        }
        return new ItemLayerModel(b.build(), overrides);
    }
    // ---- added by tools/stubgen --merge
    /** Forge's item quads for one sprite: its front and back, and one thin side quad on every edge of an opaque pixel (the item's thickness). Without the sprite's pixels (none yet), front and back only. */
    public static com.google.common.collect.ImmutableList getQuadsForSprite(int tint, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite s, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format, java.util.Optional transform) {
        float u0 = s.func_94209_e(), u1 = s.func_94212_f(), v0 = s.func_94206_g(), v1 = s.func_94210_h(), zf = 7.5F / 16F, zb = 8.5F / 16F;
        var out = new com.google.common.collect.ImmutableList.Builder<legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad>();
        out.add(quad(legacybridge.v1122.net.minecraft.util.EnumFacing.NORTH, s, tint, format, new float[][] {{0, 0, zf, u0, v1}, {0, 1, zf, u0, v0}, {1, 1, zf, u1, v0}, {1, 0, zf, u1, v1}}));
        out.add(quad(legacybridge.v1122.net.minecraft.util.EnumFacing.SOUTH, s, tint, format, new float[][] {{0, 0, zb, u0, v1}, {1, 0, zb, u1, v1}, {1, 1, zb, u1, v0}, {0, 1, zb, u0, v0}}));
        boolean[] px = legacybridge.facade.backend.Backend.Holder.get().spriteOpaque(s.func_94215_i());
        int w = s.func_94211_a(), h = s.func_94216_b();
        if (px != null && w > 0 && h > 0 && px.length == w * h) {
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                if (!px[y * w + x]) continue;
                float xl = (float) x / w, xr = (float) (x + 1) / w, yt = 1F - (float) y / h, yb = 1F - (float) (y + 1) / h;
                float u = u0 + (u1 - u0) * (x + 0.5F) / w, v = v0 + (v1 - v0) * (y + 0.5F) / h; // the pixel's own colour
                if (x == 0 || !px[y * w + x - 1]) out.add(quad(legacybridge.v1122.net.minecraft.util.EnumFacing.WEST, s, tint, format, new float[][] {{xl, yb, zf, u, v}, {xl, yb, zb, u, v}, {xl, yt, zb, u, v}, {xl, yt, zf, u, v}}));
                if (x == w - 1 || !px[y * w + x + 1]) out.add(quad(legacybridge.v1122.net.minecraft.util.EnumFacing.EAST, s, tint, format, new float[][] {{xr, yb, zb, u, v}, {xr, yb, zf, u, v}, {xr, yt, zf, u, v}, {xr, yt, zb, u, v}}));
                if (y == 0 || !px[(y - 1) * w + x]) out.add(quad(legacybridge.v1122.net.minecraft.util.EnumFacing.UP, s, tint, format, new float[][] {{xl, yt, zb, u, v}, {xr, yt, zb, u, v}, {xr, yt, zf, u, v}, {xl, yt, zf, u, v}}));
                if (y == h - 1 || !px[(y + 1) * w + x]) out.add(quad(legacybridge.v1122.net.minecraft.util.EnumFacing.DOWN, s, tint, format, new float[][] {{xl, yb, zf, u, v}, {xr, yb, zf, u, v}, {xr, yb, zb, u, v}, {xl, yb, zb, u, v}}));
            }
        }
        return out.build();
    }
    private static legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad quad(legacybridge.v1122.net.minecraft.util.EnumFacing side, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite s, int tint, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format, float[][] v) {
        int[] d = new int[28];
        for (int i = 0; i < 4; i++) {
            d[i * 7] = Float.floatToRawIntBits(v[i][0]); d[i * 7 + 1] = Float.floatToRawIntBits(v[i][1]); d[i * 7 + 2] = Float.floatToRawIntBits(v[i][2]);
            d[i * 7 + 3] = -1; d[i * 7 + 4] = Float.floatToRawIntBits(v[i][3]); d[i * 7 + 5] = Float.floatToRawIntBits(v[i][4]);
        }
        return new legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad(d, tint, side, s, true, format);
    }
    // ---- added by tools/stubgen --merge
    public ItemLayerModel(com.google.common.collect.ImmutableList p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList p1) {
        textures = p0; overrides = p1;
    }
}
