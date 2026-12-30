package legacybridge.facade;

import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

/** What a crafting ingredient leaves behind: a mod may say so with 1.12.2's no-argument hasContainerItem alone. */
class ContainerItemTest {
    @Test
    void theNoArgumentOverrideCounts() {
        var saw = new Item() {
            @Override public boolean func_77634_r() { return true; }
            @Override public ItemStack getContainerItem(ItemStack s) { return s; }
        };
        var stack = new ItemStack(saw);
        assertSame(stack, ForgeHooks.getContainerItem(stack));
    }
}
