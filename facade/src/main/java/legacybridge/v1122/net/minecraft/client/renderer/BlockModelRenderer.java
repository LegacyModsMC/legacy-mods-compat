// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockModelRenderer {
    public boolean func_178267_a(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, legacybridge.v1122.net.minecraft.util.math.BlockPos p3, legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder p4, boolean p5) {
        legacybridge.facade.Stub.hit("BlockModelRenderer.func_178267_a(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/client/renderer/block/model/IBakedModel;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/client/renderer/BufferBuilder;Z)Z");
        return false;
    }
    protected BlockModelRenderer() {}
    static final BlockModelRenderer LEGACY_BRIDGE = new BlockModelRenderer();
    // ---- added by tools/stubgen --merge
    public void func_178262_a(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p0, float p1, float p2, float p3, float p4) {
        // renderModelBrightnessColor: the model's quads as an entity renderer draws them, with the block atlas bound
        var buffer = Tessellator.func_178181_a().func_178180_c();
        buffer.func_181668_a(7, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b);
        for (int side = 0; side <= 6; side++)
            for (Object q : p0.func_188616_a(null, side == 6 ? null : legacybridge.v1122.net.minecraft.util.EnumFacing.values()[side], 0L)) buffer.func_178981_a(((legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad) q).func_178209_a());
        Tessellator.func_178181_a().func_78381_a();
    }
    // ---- added by tools/stubgen --merge
    public boolean func_187493_a(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, legacybridge.v1122.net.minecraft.util.math.BlockPos p3, legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder p4, boolean p5, long p6) {
        legacybridge.facade.Stub.hit("BlockModelRenderer.func_187493_a(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/client/renderer/block/model/IBakedModel;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/client/renderer/BufferBuilder;ZJ)Z");
        return false;
    }
}
