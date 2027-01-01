package legacybridge.v1122.net.minecraftforge.registries;

public class GameData {
    public static final legacybridge.v1122.net.minecraft.util.ResourceLocation RECIPES = new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft:recipes");
    /** As Forge: the entry goes into the registry of its type (Thaumcraft's arcane recipes arrive this way, outside the recipe event's own registry). */
    public static IForgeRegistryEntry register_impl(IForgeRegistryEntry entry) {
        for (var reg : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.inEventOrder())
            if (reg.getRegistrySuperType().isInstance(entry)) { reg.register(entry); return entry; }
        throw new IllegalArgumentException("no registry holds " + entry.getClass().getName());
    }
    protected GameData() {}
    public static ForgeRegistry getEntityRegistry() {
        return legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeEntries();
    }
}
