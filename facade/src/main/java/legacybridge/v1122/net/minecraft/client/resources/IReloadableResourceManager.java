package legacybridge.v1122.net.minecraft.client.resources;

public interface IReloadableResourceManager extends IResourceManager {
    default void func_110542_a(IResourceManagerReloadListener p0) {
        legacybridge.facade.Stub.hit("IReloadableResourceManager.func_110542_a(Lnet/minecraft/client/resources/IResourceManagerReloadListener;)V");
    }
}
