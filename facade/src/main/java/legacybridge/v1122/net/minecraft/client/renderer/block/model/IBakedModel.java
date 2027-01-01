package legacybridge.v1122.net.minecraft.client.renderer.block.model;

import legacybridge.facade.Stub;

public interface IBakedModel {
    default java.util.List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1, long p2) {
        Stub.hit("IBakedModel.func_188616_a(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/EnumFacing;J)Ljava/util/List;");
        return null;
    }
    default boolean func_177555_b() {
        Stub.hit("IBakedModel.func_177555_b()Z");
        return false;
    }
    /** Forge: ambient occlusion for that state; the model's own answer unless overridden */
    default boolean isAmbientOcclusion(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return func_177555_b(); }
    default boolean func_177556_c() {
        Stub.hit("IBakedModel.func_177556_c()Z");
        return false;
    }
    default boolean func_188618_c() {
        Stub.hit("IBakedModel.func_188618_c()Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_177554_e() {
        Stub.hit("IBakedModel.func_177554_e()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;");
        return null;
    }
    default ItemCameraTransforms func_177552_f() {
        Stub.hit("IBakedModel.func_177552_f()Lnet/minecraft/client/renderer/block/model/ItemCameraTransforms;");
        return null;
    }
    default ItemOverrideList func_188617_f() {
        Stub.hit("IBakedModel.func_188617_f()Lnet/minecraft/client/renderer/block/model/ItemOverrideList;");
        return null;
    }
    /** Forge's default: this model with no matrix of its own (its camera transforms are read through func_177552_f). */
    default org.apache.commons.lang3.tuple.Pair handlePerspective(ItemCameraTransforms.TransformType p0) {
        return org.apache.commons.lang3.tuple.Pair.of(this, null);
    }
}
