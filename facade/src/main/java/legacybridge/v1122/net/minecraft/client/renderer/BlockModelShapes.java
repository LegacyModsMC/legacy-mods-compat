package legacybridge.v1122.net.minecraft.client.renderer;

import legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager;

public class BlockModelShapes {
    public static final BlockModelShapes LEGACY_BRIDGE = new BlockModelShapes();
    /** getModelForState: the state's model location from its block's state mapper, then the model its mod baked (missing model otherwise) */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel func_178125_b(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) {
        var block = p0.func_177230_c();
        var mapper = legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeStateMappers().get(block);
        if (mapper == null) mapper = DEFAULT;
        Object mrl = mapper instanceof legacybridge.v1122.net.minecraft.client.renderer.block.statemap.StateMapperBase b ? b.legacyBridgeLocation(p0) : mapper.func_178130_a(block).get(p0);
        return ModelManager.LEGACY_BRIDGE.func_174953_a((legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation) mrl);
    }
    protected BlockModelShapes() {}
    private static final legacybridge.v1122.net.minecraft.client.renderer.block.statemap.IStateMapper DEFAULT = new legacybridge.v1122.net.minecraft.client.renderer.block.statemap.DefaultStateMapper();
    /** getTexture: the block's particle sprite (lava in Thaumcraft's golem press, water in its crucible), as 1.12.2; the missing sprite when unknown, never null */
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_178122_a(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) {
        var atlas = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
        String name = legacybridge.facade.backend.Backend.Holder.get().blockSprite(p0);
        return name == null ? atlas.func_174944_f() : atlas.func_110572_b(name);
    }
    public ModelManager func_178126_b() { return ModelManager.LEGACY_BRIDGE; }
    /** getBlockStateMapper */
    public legacybridge.v1122.net.minecraft.client.renderer.block.statemap.BlockStateMapper func_178120_a() { return legacybridge.v1122.net.minecraft.client.renderer.block.statemap.BlockStateMapper.LEGACY_BRIDGE; }
}
