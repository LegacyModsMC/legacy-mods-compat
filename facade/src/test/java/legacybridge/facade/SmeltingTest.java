package legacybridge.facade;

import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SmeltingTest {
    @Test
    void blockSmeltingMatchesAnyMetadataAsForge() {
        GameRegistry.addSmelting(Blocks.field_150348_b, new ItemStack(Blocks.field_150347_e), 1F); // stone: any metadata
        assertFalse(FurnaceRecipes.func_77602_a().func_151395_a(new ItemStack(Blocks.field_150348_b, 1, 2)).func_190926_b());
    }

    @Test
    void everyWayToAddARecipeWorks() {
        GameRegistry.addSmelting(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(Blocks.field_150346_d), new ItemStack(Blocks.field_150347_e), 1F); // dirt, by item
        FurnaceRecipes.func_77602_a().func_151393_a(Blocks.field_150351_n, new ItemStack(Blocks.field_150347_e), 1F); // gravel, by block
        assertFalse(FurnaceRecipes.func_77602_a().func_151395_a(new ItemStack(Blocks.field_150346_d)).func_190926_b());
        assertFalse(FurnaceRecipes.func_77602_a().func_151395_a(new ItemStack(Blocks.field_150351_n)).func_190926_b());
    }
}
