// Started as a GENERATED STUB (tools/stubgen); hand-implemented: the game's own monster room.
package legacybridge.v1122.net.minecraft.world.gen.feature;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldGenDungeons extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator {
    public WorldGenDungeons() {}
    /** shortcut: the game's room with today's mobs and loot, not 1.12.2's */
    public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) {
        return p0 instanceof legacybridge.facade.world.BridgedWorld w && w.access() != null && w.access().dungeon(p2.func_177958_n(), p2.func_177956_o(), p2.func_177952_p(), p1);
    }
}
