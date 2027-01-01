package legacybridge.v1122.net.minecraftforge.fml.common.registry;

public class VillagerRegistry {
    protected VillagerRegistry() {}

    public static class VillagerCareer {
        public VillagerCareer(VillagerRegistry.VillagerProfession p0, String p1) {}
        /** shortcut: trades are accepted and ignored (villagers aren't bridged). */
        public VillagerRegistry.VillagerCareer addTrade(int p0, legacybridge.v1122.net.minecraft.entity.passive.EntityVillager.ITradeList[] p1) { return this; }
        protected VillagerCareer() {}
    }

    public static class VillagerProfession extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
        public VillagerProfession(String p0, String p1, String p2) { setRegistryName(p0); }
        protected VillagerProfession() {}
    }
    private static final VillagerRegistry INSTANCE = new VillagerRegistry();
    public static VillagerRegistry instance() { return INSTANCE; }
    // shortcut: 1.12.2's village pieces are not generated, so a mod's village building is accepted and never built.
    public void registerVillageCreationHandler(VillagerRegistry.IVillageCreationHandler handler) {}
    public interface IVillageCreationHandler {
    }
}
