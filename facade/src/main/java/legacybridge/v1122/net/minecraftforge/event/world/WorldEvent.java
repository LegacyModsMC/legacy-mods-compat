// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.world;

import java.util.List;
import legacybridge.v1122.net.minecraft.entity.EnumCreatureType;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;

/** Forge 1.12.2 WorldEvent: an event about one world (IC2's energy tile events extend it). */
public class WorldEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final World world;
    public WorldEvent(World world) { this.world = world; }
    public World getWorld() { return world; }
    protected WorldEvent() { this(null); }

    public static class Load extends WorldEvent {
        public Load(World world) { super(world); }
        protected Load() {}
    }
    public static class Unload extends WorldEvent {
        public Unload(World world) { super(world); }
        protected Unload() {}
    }
    /** What may spawn at a place (server): handlers change the list. */
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class PotentialSpawns extends WorldEvent {
        private EnumCreatureType type;
        private BlockPos pos;
        private List list;
        protected PotentialSpawns() {}
        public PotentialSpawns(World world, EnumCreatureType type, BlockPos pos, List list) { super(world); this.type = type; this.pos = pos; this.list = list; }
        public EnumCreatureType getType() { return type; }
        public BlockPos getPos() { return pos; }
        public List getList() { return list; }
    }
    public static class Save extends WorldEvent {
        public Save(World world) { super(world); }
        protected Save() {}
    }
}
