// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.world;

/** Forge 1.12.2 WorldEvent: an event about one world (IC2's energy tile events extend it). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final legacybridge.v1122.net.minecraft.world.World world;
    public WorldEvent(legacybridge.v1122.net.minecraft.world.World world) { this.world = world; }
    public legacybridge.v1122.net.minecraft.world.World getWorld() { return world; }
    protected WorldEvent() { this(null); }

    public static class Load extends WorldEvent {
        public Load(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
        protected Load() {}
    }
    public static class Unload extends WorldEvent {
        public Unload(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
        protected Unload() {}
    }
    // ---- added by tools/stubgen --merge
    /** What may spawn at a place (server): handlers change the list. */
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class PotentialSpawns extends WorldEvent {
        private legacybridge.v1122.net.minecraft.entity.EnumCreatureType type;
        private legacybridge.v1122.net.minecraft.util.math.BlockPos pos;
        private java.util.List list;
        protected PotentialSpawns() {}
        public PotentialSpawns(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EnumCreatureType type, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, java.util.List list) { super(world); this.type = type; this.pos = pos; this.list = list; }
        public legacybridge.v1122.net.minecraft.entity.EnumCreatureType getType() { return type; }
        public legacybridge.v1122.net.minecraft.util.math.BlockPos getPos() { return pos; }
        public java.util.List getList() { return list; }
    }
    // ---- added by tools/stubgen --merge
    public static class Save extends legacybridge.v1122.net.minecraftforge.event.world.WorldEvent {
        public Save(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
        protected Save() {}
    }
}
