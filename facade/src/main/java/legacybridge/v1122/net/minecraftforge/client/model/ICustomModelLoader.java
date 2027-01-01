package legacybridge.v1122.net.minecraftforge.client.model;

public interface ICustomModelLoader extends legacybridge.v1122.net.minecraftforge.client.resource.ISelectiveResourceReloadListener {
    default boolean accepts(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        legacybridge.facade.Stub.hit("ICustomModelLoader.accepts(Lnet/minecraft/util/ResourceLocation;)Z");
        return false;
    }
    default IModel loadModel(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        legacybridge.facade.Stub.hit("ICustomModelLoader.loadModel(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraftforge/client/model/IModel;");
        return null;
    }
}
