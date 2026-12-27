package legacybridge.facade.client;

import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;

/** Forge's "missing model" for the bridge: no dependencies, no textures, and a baked model that is the missing-texture cube. Mods ask for it as a fallback (CodeChickenLib's blockstate loader). */
public final class LegacyMissingModel implements legacybridge.v1122.net.minecraftforge.client.model.IModel {
    public static final LegacyMissingModel INSTANCE = new LegacyMissingModel();
    private LegacyMissingModel() {}

    @Override public IBakedModel bake(legacybridge.v1122.net.minecraftforge.common.model.IModelState state, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format,
            java.util.function.Function textures) { return CUBE; }

    /** 1.12.2's missing model: a full cube in the missing texture (the backend maps the sprite name "missingno" to the game's purple and black one). */
    public static final IBakedModel CUBE = cube();

    private static IBakedModel cube() {
        var sprite = new legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite("missingno") {};
        return new IBakedModel() {
            private java.util.List quads; private int generation = -1; // the sprite's atlas place is only known once the client has stitched, and moves when it stitches again
            @Override public synchronized java.util.List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.util.EnumFacing side, long rand) {
                if (side != null) return java.util.List.of();
                if (quads == null || generation != legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite.legacyBridgeAtlasGeneration) {
                    generation = legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite.legacyBridgeAtlasGeneration;
                    var q = new java.util.ArrayList<legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad>();
                    for (var f : legacybridge.v1122.net.minecraft.util.EnumFacing.values()) q.add(LegacyJsonModel.quad(new float[] {0, 0, 0, 1, 1, 1}, f, sprite, new float[] {0, 0, 16, 16}, -1, null));
                    quads = q;
                }
                return quads;
            }
            @Override public boolean func_177555_b() { return true; }
            @Override public boolean func_177556_c() { return true; }
            @Override public boolean func_188618_c() { return false; }
            @Override public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_177554_e() { return sprite; }
        };
    }
}
