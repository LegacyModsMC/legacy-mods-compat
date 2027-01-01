package legacybridge.v1122.net.minecraftforge.registries;

import legacybridge.facade.Stub;

public interface IForgeRegistryModifiable<V> extends IForgeRegistry {
    default void clear() {
        Stub.hit("IForgeRegistryModifiable.clear()V");
    }
    default IForgeRegistryEntry remove(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        Stub.hit("IForgeRegistryModifiable.remove(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraftforge/registries/IForgeRegistryEntry;");
        return null;
    }
    default boolean isLocked() {
        Stub.hit("IForgeRegistryModifiable.isLocked()Z");
        return false;
    }
}
