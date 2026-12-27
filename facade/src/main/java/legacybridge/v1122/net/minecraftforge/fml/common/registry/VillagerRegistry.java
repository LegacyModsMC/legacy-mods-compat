// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.registry;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class VillagerRegistry {
    protected VillagerRegistry() {}

    public static class VillagerCareer {
        public VillagerCareer(legacybridge.v1122.net.minecraftforge.fml.common.registry.VillagerRegistry.VillagerProfession p0, java.lang.String p1) {}
        /** shortcut: trades are accepted and ignored (villagers aren't bridged). */
        public legacybridge.v1122.net.minecraftforge.fml.common.registry.VillagerRegistry.VillagerCareer addTrade(int p0, legacybridge.v1122.net.minecraft.entity.passive.EntityVillager.ITradeList[] p1) { return this; }
        protected VillagerCareer() {}
    }

    public static class VillagerProfession extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
        public VillagerProfession(java.lang.String p0, java.lang.String p1, java.lang.String p2) { setRegistryName(p0); }
        protected VillagerProfession() {}
    }
}
