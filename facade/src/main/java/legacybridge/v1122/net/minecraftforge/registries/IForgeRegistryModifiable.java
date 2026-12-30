// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.registries;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IForgeRegistryModifiable<V> extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry {
    default void clear() {
        legacybridge.facade.Stub.hit("IForgeRegistryModifiable.clear()V");
    }
    default legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry remove(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        legacybridge.facade.Stub.hit("IForgeRegistryModifiable.remove(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraftforge/registries/IForgeRegistryEntry;");
        return null;
    }
    default boolean isLocked() {
        legacybridge.facade.Stub.hit("IForgeRegistryModifiable.isLocked()Z");
        return false;
    }
}
