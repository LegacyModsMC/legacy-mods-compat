package legacybridge.v1122.net.minecraftforge.registries;

public interface IForgeRegistryInternal<V> extends IForgeRegistry {
    default void setSlaveMap(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, Object p1) {
        legacybridge.facade.Stub.hit("IForgeRegistryInternal.setSlaveMap(Lnet/minecraft/util/ResourceLocation;Ljava/lang/Object;)V");
    }
}
