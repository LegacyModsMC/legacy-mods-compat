package legacybridge.facade;

import legacybridge.facade.world.BridgedPlayer;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** getPlayerRelativeBlockHardness, as Forge 1.12.2's blockStrength (GraviSuite's 3x3 drill mines only blocks where it isn't 0). */
class BlockStrengthTest {
    @Test
    void shareOfTheBlockOneTickBreaks() {
        Block stone = new Block(Material.field_151576_e).func_149711_c(1.5F), bedrock = new Block(Material.field_151576_e).func_149722_s();
        World w = new World() { @Override public IBlockState func_180495_p(BlockPos p) { return stone.func_176223_P(); } };
        BlockPos at = new BlockPos(0, 64, 0);
        var player = new BridgedPlayer(w, "p", java.util.UUID.randomUUID());

        // bare hand: stone needs a tool, so 1/100 of the speed over hardness
        assertEquals(1F / 1.5F / 100F, stone.func_180647_a(stone.func_176223_P(), player, w, at), 1e-6);
        assertEquals(0F, bedrock.func_180647_a(bedrock.func_176223_P(), player, w, at), "unbreakable");

        Item drill = new Item() {
            @Override public float func_150893_a(ItemStack s, IBlockState st) { return 8F; }
            @Override public boolean canHarvestBlock(IBlockState st, ItemStack s) { return true; }
        };
        player.func_184611_a(EnumHand.MAIN_HAND, new ItemStack(drill));
        assertEquals(8F / 1.5F / 30F, stone.func_180647_a(stone.func_176223_P(), player, w, at), 1e-6);
    }
}
