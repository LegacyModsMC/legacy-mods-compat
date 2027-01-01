package legacybridge.v1122.net.minecraftforge.event.terraingen;

public class DecorateBiomeEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected DecorateBiomeEvent() {}

    public static class Decorate extends DecorateBiomeEvent {
        protected Decorate() {}

        public enum EventType {
            BIG_SHROOM, CACTUS, CLAY, DEAD_BUSH, DESERT_WELL, LILYPAD, FLOWERS, FOSSIL, GRASS, ICE, LAKE_WATER, LAKE_LAVA, PUMPKIN, REED, ROCK, SAND, SAND_PASS2, SHROOM, TREE, CUSTOM;
        }
    }

    public static class Post extends DecorateBiomeEvent {
        public Post(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.ChunkPos p2) {
            legacybridge.facade.Stub.hit("DecorateBiomeEvent$Post.<init>(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/ChunkPos;)V");
        }
        protected Post() {}
    }

    public static class Pre extends DecorateBiomeEvent {
        public Pre(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.ChunkPos p2) {
            legacybridge.facade.Stub.hit("DecorateBiomeEvent$Pre.<init>(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/ChunkPos;)V");
        }
        protected Pre() {}
    }
}
