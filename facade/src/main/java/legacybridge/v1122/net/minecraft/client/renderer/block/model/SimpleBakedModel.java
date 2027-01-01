package legacybridge.v1122.net.minecraft.client.renderer.block.model;

import legacybridge.facade.Stub;

public class SimpleBakedModel implements IBakedModel {
    protected SimpleBakedModel() {}
    public static class Builder {
        public Builder(ModelBlock p0, ItemOverrideList p1) {
            Stub.hit("SimpleBakedModel$Builder.<init>(Lnet/minecraft/client/renderer/block/model/ModelBlock;Lnet/minecraft/client/renderer/block/model/ItemOverrideList;)V");
        }
        public SimpleBakedModel.Builder func_177650_a(legacybridge.v1122.net.minecraft.util.EnumFacing p0, BakedQuad p1) {
            Stub.hit("SimpleBakedModel$Builder.func_177650_a(Lnet/minecraft/util/EnumFacing;Lnet/minecraft/client/renderer/block/model/BakedQuad;)Lnet/minecraft/client/renderer/block/model/SimpleBakedModel$Builder;");
            return this;
        }
        public SimpleBakedModel.Builder func_177648_a(BakedQuad p0) {
            Stub.hit("SimpleBakedModel$Builder.func_177648_a(Lnet/minecraft/client/renderer/block/model/BakedQuad;)Lnet/minecraft/client/renderer/block/model/SimpleBakedModel$Builder;");
            return this;
        }
        public SimpleBakedModel.Builder func_177646_a(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite p0) {
            Stub.hit("SimpleBakedModel$Builder.func_177646_a(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)Lnet/minecraft/client/renderer/block/model/SimpleBakedModel$Builder;");
            return this;
        }
        protected Builder() {}
    }
}
