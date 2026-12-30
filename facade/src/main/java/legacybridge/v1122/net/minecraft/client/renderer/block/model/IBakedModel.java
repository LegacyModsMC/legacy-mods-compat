// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.block.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IBakedModel {
    default java.util.List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1, long p2) {
        legacybridge.facade.Stub.hit("IBakedModel.func_188616_a(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/EnumFacing;J)Ljava/util/List;");
        return null;
    }
    default boolean func_177555_b() {
        legacybridge.facade.Stub.hit("IBakedModel.func_177555_b()Z");
        return false;
    }
    /** Forge: ambient occlusion for that state; the model's own answer unless overridden */
    default boolean isAmbientOcclusion(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return func_177555_b(); }
    default boolean func_177556_c() {
        legacybridge.facade.Stub.hit("IBakedModel.func_177556_c()Z");
        return false;
    }
    default boolean func_188618_c() {
        legacybridge.facade.Stub.hit("IBakedModel.func_188618_c()Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_177554_e() {
        legacybridge.facade.Stub.hit("IBakedModel.func_177554_e()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms func_177552_f() {
        legacybridge.facade.Stub.hit("IBakedModel.func_177552_f()Lnet/minecraft/client/renderer/block/model/ItemCameraTransforms;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList func_188617_f() {
        legacybridge.facade.Stub.hit("IBakedModel.func_188617_f()Lnet/minecraft/client/renderer/block/model/ItemOverrideList;");
        return null;
    }
    /** Forge's default: this model with no matrix of its own (its camera transforms are read through func_177552_f). */
    default org.apache.commons.lang3.tuple.Pair handlePerspective(legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p0) {
        return org.apache.commons.lang3.tuple.Pair.of(this, null);
    }
}
