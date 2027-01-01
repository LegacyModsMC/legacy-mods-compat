package legacybridge.v1122.net.minecraftforge.client.model.pipeline;

import legacybridge.facade.Stub;

public interface IVertexConsumer {
    default legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat getVertexFormat() {
        Stub.hit("IVertexConsumer.getVertexFormat()Lnet/minecraft/client/renderer/vertex/VertexFormat;");
        return null;
    }
    default void setQuadTint(int p0) {
        Stub.hit("IVertexConsumer.setQuadTint(I)V");
    }
    default void setQuadOrientation(legacybridge.v1122.net.minecraft.util.EnumFacing p0) {
        Stub.hit("IVertexConsumer.setQuadOrientation(Lnet/minecraft/util/EnumFacing;)V");
    }
    default void setApplyDiffuseLighting(boolean p0) {
        Stub.hit("IVertexConsumer.setApplyDiffuseLighting(Z)V");
    }
    default void setTexture(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite p0) {
        Stub.hit("IVertexConsumer.setTexture(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V");
    }
    default void put(int p0, float[] p1) {
        Stub.hit("IVertexConsumer.put(I[F)V");
    }
}
