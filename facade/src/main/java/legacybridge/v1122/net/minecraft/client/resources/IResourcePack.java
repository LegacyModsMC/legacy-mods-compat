package legacybridge.v1122.net.minecraft.client.resources;

import legacybridge.facade.Stub;

public interface IResourcePack {
    default java.io.InputStream func_110590_a(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) throws java.io.IOException {
        Stub.hit("IResourcePack.func_110590_a(Lnet/minecraft/util/ResourceLocation;)Ljava/io/InputStream;");
        return null;
    }
    default boolean func_110589_b(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        Stub.hit("IResourcePack.func_110589_b(Lnet/minecraft/util/ResourceLocation;)Z");
        return false;
    }
    default java.util.Set func_110587_b() {
        Stub.hit("IResourcePack.func_110587_b()Ljava/util/Set;");
        return null;
    }
    default String func_130077_b() {
        Stub.hit("IResourcePack.func_130077_b()Ljava/lang/String;");
        return null;
    }
}
