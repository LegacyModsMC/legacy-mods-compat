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
    // ---- added by tools/stubgen --merge
    private static final VillagerRegistry INSTANCE = new VillagerRegistry();
    public static VillagerRegistry instance() { return INSTANCE; }
    // shortcut: 1.12.2's village pieces are not generated, so a mod's village building is accepted and never built.
    public void registerVillageCreationHandler(legacybridge.v1122.net.minecraftforge.fml.common.registry.VillagerRegistry.IVillageCreationHandler handler) {}
    public interface IVillageCreationHandler {
        default legacybridge.v1122.net.minecraft.world.gen.structure.StructureVillagePieces.PieceWeight getVillagePieceWeight(java.util.Random p0, int p1) {
            legacybridge.facade.Stub.hit("VillagerRegistry$IVillageCreationHandler.getVillagePieceWeight(Ljava/util/Random;I)Lnet/minecraft/world/gen/structure/StructureVillagePieces$PieceWeight;");
            return null;
        }
        default java.lang.Class getComponentClass() {
            legacybridge.facade.Stub.hit("VillagerRegistry$IVillageCreationHandler.getComponentClass()Ljava/lang/Class;");
            return null;
        }
        default legacybridge.v1122.net.minecraft.world.gen.structure.StructureVillagePieces.Village buildComponent(legacybridge.v1122.net.minecraft.world.gen.structure.StructureVillagePieces.PieceWeight p0, legacybridge.v1122.net.minecraft.world.gen.structure.StructureVillagePieces.Start p1, java.util.List p2, java.util.Random p3, int p4, int p5, int p6, legacybridge.v1122.net.minecraft.util.EnumFacing p7, int p8) {
            legacybridge.facade.Stub.hit("VillagerRegistry$IVillageCreationHandler.buildComponent(Lnet/minecraft/world/gen/structure/StructureVillagePieces$PieceWeight;Lnet/minecraft/world/gen/structure/StructureVillagePieces$Start;Ljava/util/List;Ljava/util/Random;IIILnet/minecraft/util/EnumFacing;I)Lnet/minecraft/world/gen/structure/StructureVillagePieces$Village;");
            return null;
        }
    }
}
