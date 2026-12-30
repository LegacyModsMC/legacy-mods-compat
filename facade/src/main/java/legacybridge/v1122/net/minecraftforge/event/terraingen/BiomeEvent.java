// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.terraingen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BiomeEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected BiomeEvent() {}

    public static class BiomeColor extends legacybridge.v1122.net.minecraftforge.event.terraingen.BiomeEvent {
        public int getNewColor() {
            legacybridge.facade.Stub.hit("BiomeEvent$BiomeColor.getNewColor()I");
            return 0;
        }
        protected BiomeColor() {}
    }

    public static class GetWaterColor extends legacybridge.v1122.net.minecraftforge.event.terraingen.BiomeEvent.BiomeColor {
        public GetWaterColor(legacybridge.v1122.net.minecraft.world.biome.Biome p0, int p1) {
            legacybridge.facade.Stub.hit("BiomeEvent$GetWaterColor.<init>(Lnet/minecraft/world/biome/Biome;I)V");
        }
        protected GetWaterColor() {}
    }
}
