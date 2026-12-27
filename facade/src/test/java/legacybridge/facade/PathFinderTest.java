package legacybridge.facade;

import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.pathfinding.PathFinder;
import legacybridge.v1122.net.minecraft.pathfinding.SwimNodeProcessor;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** A path through the points a node processor offers: a fish in a tank, with a glass wall across it. */
class PathFinderTest {
    private static final Block WATER = new Block(Material.field_151586_h), GLASS = new Block(Material.field_151592_s);

    /** Water x 0..10, y 0..2, z 0..6; the wall at x 5 is open only at z 6 (or nowhere). */
    private static World tank(boolean gap) {
        return new World() {
            @Override public IBlockState func_180495_p(BlockPos p) {
                int x = p.func_177958_n(), y = p.func_177956_o(), z = p.func_177952_p();
                boolean in = x >= 0 && x <= 10 && y >= 0 && y <= 2 && z >= 0 && z <= 6;
                return (in && (x != 5 || gap && z == 6) ? WATER : GLASS).func_176223_P();
            }
        };
    }

    private static legacybridge.v1122.net.minecraft.pathfinding.Path swim(World w) {
        var fish = new EntityLiving(w) {};
        fish.field_70130_N = 0.4F; fish.field_70131_O = 0.4F;
        fish.func_70107_b(1.5, 1, 1.5);
        return new PathFinder(new SwimNodeProcessor()).legacyBridgeFind(w, fish, 9.5, 1, 1.5, 32F);
    }

    @Test void goesRoundTheWall() {
        var path = swim(tank(true));
        var end = path.func_75870_c();
        assertEquals("9 1 1", end.field_75839_a + " " + end.field_75837_b + " " + end.field_75838_c);
        assertEquals(8 + 5 + 5 + 1, path.func_75874_d(), "eight along, five to the gap, five back, and where it starts");
        for (int i = 0; i < path.func_75874_d(); i++) if (path.func_75877_a(i).field_75839_a == 5) assertEquals(6, path.func_75877_a(i).field_75838_c);
    }

    @Test void stopsAtTheWallWhenThereIsNoWay() {
        assertEquals(4, swim(tank(false)).func_75870_c().field_75839_a, "the nearest it can get");
    }
}
