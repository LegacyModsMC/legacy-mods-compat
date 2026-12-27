package legacybridge.facade;

import legacybridge.v1122.mezz.jei.startup.StackHelper;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JeiStackHelperTest {
    record In(List<ItemStack> all) implements legacybridge.v1122.mezz.jei.api.gui.IGuiIngredient<ItemStack> {
        @Override public ItemStack getDisplayedIngredient() { return all.get(0); }
        @Override public List<ItemStack> getAllIngredients() { return all; }
        @Override public boolean isInput() { return true; }
    }

    @Test
    void matchesInputsToAvailableStacksAndReportsMissing() {
        Item a = new Item(), b = new Item(), c = new Item();
        var available = Map.of(10, new ItemStack(a, 1, 0), 11, new ItemStack(b, 2, 0));
        var recipe = new TreeMap<Integer, In>();
        recipe.put(1, new In(List.of(new ItemStack(a, 1, 32767)))); // any metadata
        recipe.put(2, new In(List.of(new ItemStack(b, 1, 0))));
        recipe.put(3, new In(List.of(new ItemStack(a, 1, 0)))); // the only a is taken by slot 1
        recipe.put(4, new In(List.of(new ItemStack(c, 1, 0))));
        var r = new StackHelper().getMatchingItems(available, recipe);
        assertEquals(Map.of(0, 10, 1, 11), r.matchingItems);
        assertEquals(List.of(3, 4), r.missingItems);
    }
}
