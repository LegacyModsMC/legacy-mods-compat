package legacybridge.facade;

import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AreItemsEqualTest {
    @Test
    void sameItemAndDamageIgnoringCountAndTags() {
        ItemStack granite = new ItemStack(Blocks.field_150348_b, 1, 1);
        ItemStack moreGranite = new ItemStack(Blocks.field_150348_b, 5, 1);
        moreGranite.func_190925_c("x"); // a tag doesn't matter
        assertTrue(ItemStack.func_179545_c(granite, moreGranite));
        assertFalse(ItemStack.func_179545_c(granite, new ItemStack(Blocks.field_150348_b, 1, 2)), "other damage");
        assertFalse(ItemStack.func_179545_c(granite, ItemStack.field_190927_a), "empty never equals a real stack");
        assertTrue(ItemStack.func_179545_c(ItemStack.field_190927_a, ItemStack.field_190927_a), "same object");
    }
}
