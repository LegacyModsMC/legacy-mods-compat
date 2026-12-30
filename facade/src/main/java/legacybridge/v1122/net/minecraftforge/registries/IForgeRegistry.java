// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.registries;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IForgeRegistry<T> extends java.lang.Iterable {
    default java.lang.Class getRegistrySuperType() {
        legacybridge.facade.Stub.hit("IForgeRegistry.getRegistrySuperType()Ljava/lang/Class;");
        return null;
    }
    default void register(legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry p0) {
        legacybridge.facade.Stub.hit("IForgeRegistry.register(Lnet/minecraftforge/registries/IForgeRegistryEntry;)V");
    }
    default void registerAll(legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry[] p0) {
        legacybridge.facade.Stub.hit("IForgeRegistry.registerAll([Lnet/minecraftforge/registries/IForgeRegistryEntry;)V");
    }
    default boolean containsKey(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        legacybridge.facade.Stub.hit("IForgeRegistry.containsKey(Lnet/minecraft/util/ResourceLocation;)Z");
        return false;
    }
    default boolean containsValue(legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry p0) {
        legacybridge.facade.Stub.hit("IForgeRegistry.containsValue(Lnet/minecraftforge/registries/IForgeRegistryEntry;)Z");
        return false;
    }
    default legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry getValue(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        legacybridge.facade.Stub.hit("IForgeRegistry.getValue(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraftforge/registries/IForgeRegistryEntry;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.util.ResourceLocation getKey(legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry p0) {
        legacybridge.facade.Stub.hit("IForgeRegistry.getKey(Lnet/minecraftforge/registries/IForgeRegistryEntry;)Lnet/minecraft/util/ResourceLocation;");
        return null;
    }
    default java.util.Set getKeys() {
        legacybridge.facade.Stub.hit("IForgeRegistry.getKeys()Ljava/util/Set;");
        return null;
    }
    default java.util.List getValues() {
        legacybridge.facade.Stub.hit("IForgeRegistry.getValues()Ljava/util/List;");
        return null;
    }
    default java.util.Collection getValuesCollection() {
        legacybridge.facade.Stub.hit("IForgeRegistry.getValuesCollection()Ljava/util/Collection;");
        return null;
    }
    default java.util.Set getEntries() {
        legacybridge.facade.Stub.hit("IForgeRegistry.getEntries()Ljava/util/Set;");
        return null;
    }
    default java.lang.Object getSlaveMap(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, java.lang.Class p1) {
        legacybridge.facade.Stub.hit("IForgeRegistry.getSlaveMap(Lnet/minecraft/util/ResourceLocation;Ljava/lang/Class;)Ljava/lang/Object;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public interface AddCallback<V> {
        default void onAdd(legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryInternal p0, legacybridge.v1122.net.minecraftforge.registries.RegistryManager p1, int p2, legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry p3, legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry p4) {
            legacybridge.facade.Stub.hit("IForgeRegistry$AddCallback.onAdd(Lnet/minecraftforge/registries/IForgeRegistryInternal;Lnet/minecraftforge/registries/RegistryManager;ILnet/minecraftforge/registries/IForgeRegistryEntry;Lnet/minecraftforge/registries/IForgeRegistryEntry;)V");
        }
    }
    public interface ClearCallback<V> {
        default void onClear(legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryInternal p0, legacybridge.v1122.net.minecraftforge.registries.RegistryManager p1) {
            legacybridge.facade.Stub.hit("IForgeRegistry$ClearCallback.onClear(Lnet/minecraftforge/registries/IForgeRegistryInternal;Lnet/minecraftforge/registries/RegistryManager;)V");
        }
    }
    public interface CreateCallback<V> {
        default void onCreate(legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryInternal p0, legacybridge.v1122.net.minecraftforge.registries.RegistryManager p1) {
            legacybridge.facade.Stub.hit("IForgeRegistry$CreateCallback.onCreate(Lnet/minecraftforge/registries/IForgeRegistryInternal;Lnet/minecraftforge/registries/RegistryManager;)V");
        }
    }
}
