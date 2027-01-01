package legacybridge.facade;

import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.entity.MoverType;
import legacybridge.v1122.net.minecraft.entity.item.EntityItem;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/** What 1.12.2 asked a mob by itself, found missing by tools/analyser Hooks: its simple drop, its idle sound, its footsteps; and the block it lands on. */
class MobHabitsTest {
    private static int landed, walked;
    private static final Block FLOOR = new Block(Material.field_151576_e) {
        @Override public void func_176216_a(World w, Entity e) { landed++; e.field_70181_x *= -1; }
        @Override public void func_176199_a(World w, BlockPos p, Entity e) { walked++; }
    }, AIR = new Block(Material.field_151579_a);

    private static final class Mob extends EntityLiving {
        int drops, idle, steps;
        Mob() {
            super(new World() {
                @Override public IBlockState func_180495_p(BlockPos p) { return (p.func_177956_o() < 1 ? FLOOR : AIR).func_176223_P(); }
                @Override public boolean func_175623_d(BlockPos p) { return p.func_177956_o() >= 1; }
                @Override public List func_184144_a(Entity e, AxisAlignedBB b) { return b.field_72338_b < 1 ? List.of(new AxisAlignedBB(-100, 0, -100, 100, 1, 100)) : List.of(); }
            });
            func_70107_b(0.5, 1, 0.5);
        }
        @Override protected Item func_146068_u() { return Items.field_151055_y; }
        @Override public EntityItem func_145779_a(Item item, int n) { drops += n; return null; }
        @Override public void func_70642_aH() { idle++; }
        @Override protected void func_180429_a(BlockPos p, Block b) { assertSame(FLOOR, b); steps++; }
        void die(int looting) { func_70628_a(true, looting); }
    }

    @Test void dropsUpToTwoAndMoreWithLooting() {
        int most = 0, all = 0, looted = 0;
        for (int i = 0; i < 300; i++) {
            var m = new Mob(); m.die(0); most = Math.max(most, m.drops); all += m.drops;
            m = new Mob(); m.die(3); looted = Math.max(looted, m.drops);
        }
        assertEquals(2, most);
        assertTrue(all > 0);
        assertTrue(looted > 2 && looted <= 5, "Looting III: " + looted);
    }

    @Test void walksWithStepsAndLandsOnItsBlock() {
        var m = new Mob();
        landed = walked = 0;
        for (int i = 0; i < 20; i++) { m.field_70181_x = -0.1; m.func_70091_d(MoverType.SELF, 0.25, -0.1, 0); }
        assertEquals(20, walked);
        assertEquals(20, landed);
        assertEquals(0.1, m.field_70181_x, 1e-6, "the block turned the fall around, nothing stops it afterwards");
        assertTrue(m.steps >= 2 && m.steps <= 4, "five blocks at 0.6 a step: " + m.steps);
    }

    @Test void theGamesBlocksHaveTheirSounds() {
        assertEquals("minecraft:block.wool.step", legacybridge.v1122.net.minecraft.block.SoundType.field_185854_g.func_185844_d().func_187503_a().toString());
    }
}
