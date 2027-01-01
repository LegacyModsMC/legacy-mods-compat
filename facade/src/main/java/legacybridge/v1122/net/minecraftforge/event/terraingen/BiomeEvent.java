package legacybridge.v1122.net.minecraftforge.event.terraingen;

public class BiomeEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected BiomeEvent() {}

    public static class BiomeColor extends BiomeEvent {
        protected BiomeColor() {}
    }

    public static class GetWaterColor extends BiomeEvent.BiomeColor {
        public GetWaterColor(legacybridge.v1122.net.minecraft.world.biome.Biome p0, int p1) {
            legacybridge.facade.Stub.hit("BiomeEvent$GetWaterColor.<init>(Lnet/minecraft/world/biome/Biome;I)V");
        }
        protected GetWaterColor() {}
    }
}
