// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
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
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraftforge.client.model.IModel retexture(com.google.common.collect.ImmutableMap p0) { return this; }
    // ---- added by tools/stubgen --merge
    default java.util.Optional getClip(java.lang.String p0) { return java.util.Optional.empty(); }
    default legacybridge.v1122.net.minecraftforge.client.model.IModel process(com.google.common.collect.ImmutableMap p0) { return this; }
    default legacybridge.v1122.net.minecraftforge.client.model.IModel smoothLighting(boolean p0) { return this; }
    default legacybridge.v1122.net.minecraftforge.client.model.IModel gui3d(boolean p0) { return this; }
    default legacybridge.v1122.net.minecraftforge.client.model.IModel uvlock(boolean p0) { return this; }
}
