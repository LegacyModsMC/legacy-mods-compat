package legacybridge.v1122.net.minecraftforge.client.model;

public interface IModel {
    default java.util.Collection getDependencies() { return java.util.List.of();
    }
    default java.util.Collection getTextures() { return java.util.List.of();
    }
    default legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel bake(legacybridge.v1122.net.minecraftforge.common.model.IModelState p0, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat p1, java.util.function.Function p2) {
        legacybridge.facade.Stub.hit("IModel.bake(Lnet/minecraftforge/common/model/IModelState;Lnet/minecraft/client/renderer/vertex/VertexFormat;Ljava/util/function/Function;)Lnet/minecraft/client/renderer/block/model/IBakedModel;");
        return null;
    }
    default legacybridge.v1122.net.minecraftforge.common.model.IModelState getDefaultState() { return legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation.identity();
    }
    default IModel retexture(com.google.common.collect.ImmutableMap p0) { return this; }
    default java.util.Optional getClip(String p0) { return java.util.Optional.empty(); }
    default IModel process(com.google.common.collect.ImmutableMap p0) { return this; }
    default IModel smoothLighting(boolean p0) { return this; }
    default IModel gui3d(boolean p0) { return this; }
    default IModel uvlock(boolean p0) { return this; }
}
