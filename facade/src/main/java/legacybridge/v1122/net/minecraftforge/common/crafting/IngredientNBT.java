// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.common.crafting;

import legacybridge.v1122.net.minecraft.item.ItemStack;

/** Forge 1.12.2: one exact stack, NBT included (count ignored). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class IngredientNBT extends legacybridge.v1122.net.minecraft.item.crafting.Ingredient {
    private final ItemStack stack;

    protected IngredientNBT(ItemStack stack) {
        super(stack);
        this.stack = stack;
    }

    @Override
    public boolean apply(ItemStack input) {
        if (input == null) return false;
        // Forge compares share tags (Item.getNBTShareTag), which are the stack's NBT unless an item overrides that hook.
        return stack.func_77973_b() == input.func_77973_b() && stack.func_77952_i() == input.func_77952_i()
                && java.util.Objects.equals(stack.func_77978_p(), input.func_77978_p());
    }
    /** Kept from the generated linkage surface; the same test. */
    public boolean a(ItemStack input) { return apply(input); }

    @Override public boolean isSimple() { return false; }
}
