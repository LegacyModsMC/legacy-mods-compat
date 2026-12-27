package legacybridge.facade;

import legacybridge.facade.jei.LegacyJei;
import legacybridge.v1122.mezz.jei.api.gui.IDrawable;
import legacybridge.v1122.mezz.jei.api.gui.IRecipeLayout;
import legacybridge.v1122.mezz.jei.api.ingredients.IIngredients;
import legacybridge.v1122.mezz.jei.api.recipe.BlankRecipeCategory;
import legacybridge.v1122.mezz.jei.api.recipe.BlankRecipeWrapper;
import legacybridge.v1122.mezz.jei.api.recipe.IRecipeHandler;
import legacybridge.v1122.mezz.jei.api.recipe.IRecipeWrapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** JEI 4's two ways of placing recipes (handlers, uid + factory), and a category's layout. */
class LegacyJeiTest {
    static final class Wrapper extends BlankRecipeWrapper {
        final String in;
        Wrapper(String in) { this.in = in; }
        @Override public void getIngredients(IIngredients i) { i.setInput(String.class, in); i.setOutputs(String.class, List.of(in + "!", in + "?")); }
    }

    static final class Category extends BlankRecipeCategory<IRecipeWrapper> {
        final String uid;
        Category(String uid) { this.uid = uid; }
        @Override public String getUid() { return uid; }
        @Override public String getTitle() { return uid; }
        @Override public IDrawable getBackground() { return null; }
        @Override public void setRecipe(IRecipeLayout layout, IRecipeWrapper w, IIngredients i) {
            layout.getItemStacks().init(0, true, 5, 7);
            layout.getItemStacks().init(1, false, 60, 7);
            assertEquals(List.of(List.of("a")), i.getInputs(String.class));
            assertEquals(2, i.getOutputs(String.class).size());
        }
    }

    @Test
    void handlersAndFactoriesPlaceRecipes() {
        LegacyJei jei = new LegacyJei();
        jei.addRecipeCategories(new Category("mill"), new Category("press"));
        jei.addRecipeHandlers(new IRecipeHandler<Wrapper>() {
            @Override public Class<Wrapper> getRecipeClass() { return Wrapper.class; }
            @Override public String getRecipeCategoryUid(Wrapper r) { return "mill"; }
            @Override public IRecipeWrapper getRecipeWrapper(Wrapper r) { return r; }
            @Override public boolean isRecipeValid(Wrapper r) { return true; }
        });
        jei.addRecipes(List.of(new Wrapper("a"), 42)); // 42: no handler
        jei.handleRecipes(Integer.class, n -> new Wrapper("n" + n), "press");
        jei.addRecipes(List.of(7), "press");
        jei.addRecipes(List.of(new Wrapper("x")), "minecraft.crafting"); // no such legacy category

        List<LegacyJei.Recipe> recipes = jei.recipes();
        assertEquals(List.of("mill", "press"), recipes.stream().map(r -> r.category().getUid()).toList());
        assertEquals("n7", ((Wrapper) recipes.get(1).wrapper()).in);
        assertEquals(2, jei.unplaced);

        LegacyJei.Layout layout = LegacyJei.layout(recipes.get(0));
        assertTrue(layout.items.get(0).input);
        assertEquals(60, layout.items.get(1).x);
    }

    @Test
    void animationUncoversOverACycle() {
        // A 22px progress arrow over 100 ticks: all hidden at the start, all shown at the end; inverted is the reverse.
        assertEquals(22, LegacyJei.animationMask(0, 100, 22, false));
        assertEquals(0, LegacyJei.animationMask(99, 100, 22, false));
        assertEquals(0, LegacyJei.animationMask(0, 100, 22, true));
    }

    @Test
    void tooltipCallbacksChangeLines() {
        var layout = new LegacyJei.Layout();
        layout.getFluidStacks().init(0, true, 0, 0, 16, 16, 1000, false, null);
        assertEquals(List.of("iron", "144 mB"), layout.fluids.get(0).tooltip(0, null, List.of("iron", "144 mB")));
        layout.getFluidStacks().addTooltipCallback((slot, input, fluid, lines) -> { if (slot == 0 && input) lines.set(1, "1 ingot"); });
        assertEquals(List.of("iron", "1 ingot"), layout.fluids.get(0).tooltip(0, null, List.of("iron", "144 mB")));
    }
}
