package legacybridge.v1122.net.minecraftforge.registries;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public interface IForgeRegistry<T> extends Iterable {
    default Class getRegistrySuperType() {
        Stub.hit("IForgeRegistry.getRegistrySuperType()Ljava/lang/Class;");
        return null;
    }
    default void register(IForgeRegistryEntry p0) {
        Stub.hit("IForgeRegistry.register(Lnet/minecraftforge/registries/IForgeRegistryEntry;)V");
    }
    default void registerAll(IForgeRegistryEntry[] p0) {
        Stub.hit("IForgeRegistry.registerAll([Lnet/minecraftforge/registries/IForgeRegistryEntry;)V");
    }
    default boolean containsKey(ResourceLocation p0) {
        Stub.hit("IForgeRegistry.containsKey(Lnet/minecraft/util/ResourceLocation;)Z");
        return false;
    }
    default boolean containsValue(IForgeRegistryEntry p0) {
        Stub.hit("IForgeRegistry.containsValue(Lnet/minecraftforge/registries/IForgeRegistryEntry;)Z");
        return false;
    }
    default IForgeRegistryEntry getValue(ResourceLocation p0) {
        Stub.hit("IForgeRegistry.getValue(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraftforge/registries/IForgeRegistryEntry;");
        return null;
    }
    default ResourceLocation getKey(IForgeRegistryEntry p0) {
        Stub.hit("IForgeRegistry.getKey(Lnet/minecraftforge/registries/IForgeRegistryEntry;)Lnet/minecraft/util/ResourceLocation;");
        return null;
    }
    default java.util.Set getKeys() {
        Stub.hit("IForgeRegistry.getKeys()Ljava/util/Set;");
        return null;
    }
    default java.util.List getValues() {
        Stub.hit("IForgeRegistry.getValues()Ljava/util/List;");
        return null;
    }
    default java.util.Collection getValuesCollection() {
        Stub.hit("IForgeRegistry.getValuesCollection()Ljava/util/Collection;");
        return null;
    }
    default java.util.Set getEntries() {
        Stub.hit("IForgeRegistry.getEntries()Ljava/util/Set;");
        return null;
    }
    default Object getSlaveMap(ResourceLocation p0, Class p1) {
        Stub.hit("IForgeRegistry.getSlaveMap(Lnet/minecraft/util/ResourceLocation;Ljava/lang/Class;)Ljava/lang/Object;");
        return null;
    }
    public interface AddCallback<V> {
        default void onAdd(IForgeRegistryInternal p0, RegistryManager p1, int p2, IForgeRegistryEntry p3, IForgeRegistryEntry p4) {
            Stub.hit("IForgeRegistry$AddCallback.onAdd(Lnet/minecraftforge/registries/IForgeRegistryInternal;Lnet/minecraftforge/registries/RegistryManager;ILnet/minecraftforge/registries/IForgeRegistryEntry;Lnet/minecraftforge/registries/IForgeRegistryEntry;)V");
        }
    }
    public interface ClearCallback<V> {
        default void onClear(IForgeRegistryInternal p0, RegistryManager p1) {
            Stub.hit("IForgeRegistry$ClearCallback.onClear(Lnet/minecraftforge/registries/IForgeRegistryInternal;Lnet/minecraftforge/registries/RegistryManager;)V");
        }
    }
    public interface CreateCallback<V> {
        default void onCreate(IForgeRegistryInternal p0, RegistryManager p1) {
            Stub.hit("IForgeRegistry$CreateCallback.onCreate(Lnet/minecraftforge/registries/IForgeRegistryInternal;Lnet/minecraftforge/registries/RegistryManager;)V");
        }
    }
}
