// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.registries;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GameData {
    public static final legacybridge.v1122.net.minecraft.util.ResourceLocation RECIPES = new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft:recipes");
    /** As Forge: the entry goes into the registry of its type (Thaumcraft's arcane recipes arrive this way, outside the recipe event's own registry). */
    public static legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry register_impl(legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry entry) {
        for (var reg : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.inEventOrder())
            if (reg.getRegistrySuperType().isInstance(entry)) { reg.register(entry); return entry; }
        throw new IllegalArgumentException("no registry holds " + entry.getClass().getName());
    }
    protected GameData() {}
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraftforge.registries.ForgeRegistry getEntityRegistry() {
        return legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeEntries();
    }
}
