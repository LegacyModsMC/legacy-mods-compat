package legacybridge.facade;

import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.BlockLever;
import legacybridge.v1122.net.minecraft.block.BlockSlime;
import legacybridge.v1122.net.minecraft.block.material.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** BuildCraft makes a facade of every block that says it is a full cube. */
class FullCubeTest {
    private static Block named(Block b, String name) { b.setRegistryName(name); return b; }
    private static boolean full(Block b) { return b.func_176223_P().func_185917_h(); }

    @Test
    void thinBlocksSaySo() {
        assertTrue(full(named(new Block(Material.field_151576_e), "minecraft:stone")));
        assertFalse(full(named(new Block(Material.field_151576_e), "minecraft:stone_pressure_plate")));
        assertTrue(full(named(new Block(Material.field_151576_e), "somemod:cake")), "a mod's block answers for itself");
        assertFalse(full(new BlockLever() {}));
        var slime = new BlockSlime();
        assertTrue(full(slime) && !slime.func_176223_P().func_185914_p(), "a full cube one can see through");
    }
}
