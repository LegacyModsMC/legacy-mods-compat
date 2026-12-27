// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.terraingen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class OreGenEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected OreGenEvent() {}

    public static class GenerateMinable extends legacybridge.v1122.net.minecraftforge.event.terraingen.OreGenEvent {
        protected GenerateMinable() {}

        public enum EventType {
            COAL, DIAMOND, DIRT, GOLD, GRAVEL, IRON, LAPIS, REDSTONE, QUARTZ, DIORITE, GRANITE, ANDESITE, EMERALD, SILVERFISH, CUSTOM;
        }
    }

    public static class Post extends legacybridge.v1122.net.minecraftforge.event.terraingen.OreGenEvent {
        public Post(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) {
            legacybridge.facade.Stub.hit("OreGenEvent$Post.<init>(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;)V");
        }
        protected Post() {}
    }

    public static class Pre extends legacybridge.v1122.net.minecraftforge.event.terraingen.OreGenEvent {
        public Pre(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) {
            legacybridge.facade.Stub.hit("OreGenEvent$Pre.<init>(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;)V");
        }
        protected Pre() {}
    }
}
