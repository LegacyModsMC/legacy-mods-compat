// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.registries;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RegistryManager {
    public static final RegistryManager ACTIVE = new RegistryManager();

    /** The ForgeRegistries registry with this name (recipes, items, blocks...); unknown names are an error. */
    public legacybridge.v1122.net.minecraftforge.registries.ForgeRegistry getRegistry(legacybridge.v1122.net.minecraft.util.ResourceLocation key) {
        for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.inEventOrder())
            if (r.name().equals(key)) return r;
        var v = (legacybridge.facade.registry.LegacyRegistry<?>) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.VILLAGER_PROFESSIONS;
        if (v.name().equals(key)) return v;
        throw new IllegalArgumentException("no registry named " + key);
    }
    protected RegistryManager() {}
}
