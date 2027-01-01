package legacybridge.v1122.net.minecraftforge.event.terraingen;

public class OreGenEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected OreGenEvent() {}

    public static class GenerateMinable extends OreGenEvent {
        protected GenerateMinable() {}

        public enum EventType {
            COAL, DIAMOND, DIRT, GOLD, GRAVEL, IRON, LAPIS, REDSTONE, QUARTZ, DIORITE, GRANITE, ANDESITE, EMERALD, SILVERFISH, CUSTOM;
        }
    }

    public static class Post extends OreGenEvent {
        public Post(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) {
            legacybridge.facade.Stub.hit("OreGenEvent$Post.<init>(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;)V");
        }
        protected Post() {}
    }

    public static class Pre extends OreGenEvent {
        public Pre(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) {
            legacybridge.facade.Stub.hit("OreGenEvent$Pre.<init>(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;)V");
        }
        protected Pre() {}
    }
}
