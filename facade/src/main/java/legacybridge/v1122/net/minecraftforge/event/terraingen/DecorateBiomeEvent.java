// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.terraingen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DecorateBiomeEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected DecorateBiomeEvent() {}

    public static class Decorate extends legacybridge.v1122.net.minecraftforge.event.terraingen.DecorateBiomeEvent {
        protected Decorate() {}

        public enum EventType {
            BIG_SHROOM, CACTUS, CLAY, DEAD_BUSH, DESERT_WELL, LILYPAD, FLOWERS, FOSSIL, GRASS, ICE, LAKE_WATER, LAKE_LAVA, PUMPKIN, REED, ROCK, SAND, SAND_PASS2, SHROOM, TREE, CUSTOM;
        }
    }

    public static class Post extends legacybridge.v1122.net.minecraftforge.event.terraingen.DecorateBiomeEvent {
        public Post(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.ChunkPos p2) {
            legacybridge.facade.Stub.hit("DecorateBiomeEvent$Post.<init>(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/ChunkPos;)V");
        }
        protected Post() {}
    }

    public static class Pre extends legacybridge.v1122.net.minecraftforge.event.terraingen.DecorateBiomeEvent {
        public Pre(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.ChunkPos p2) {
            legacybridge.facade.Stub.hit("DecorateBiomeEvent$Pre.<init>(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/ChunkPos;)V");
        }
        protected Pre() {}
    }
}
