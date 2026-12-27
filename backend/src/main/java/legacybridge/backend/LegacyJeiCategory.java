package legacybridge.backend;

import legacybridge.facade.jei.LegacyJei;
import legacybridge.v1122.mezz.jei.api.recipe.IRecipeCategory;
import legacybridge.v1122.mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

/**
 * A 1.12.2 JEI plugin's recipe category (JEI 4.x) as a modern JEI category: the legacy category lays out
 * each recipe (its setRecipe on a recording layout; slots become modern slots) and draws its background,
 * extras and the wrapper's info through the legacy 2D drawing (LegacyGuiDraw). Only JEI loads this class.
 */
final class LegacyJeiCategory implements mezz.jei.api.recipe.category.IRecipeCategory<LegacyJei.Recipe> {
    private static final LegacyGuiDraw DRAW = new LegacyGuiDraw();
    final IRecipeCategory<IRecipeWrapper> legacy;
    final IRecipeType<LegacyJei.Recipe> type;
    private final int width, height;
    private boolean drawFailed;

    LegacyJeiCategory(IRecipeCategory<IRecipeWrapper> legacy) {
        this.legacy = legacy;
        this.type = IRecipeType.create("legacybridge", "jei/" + path(legacy.getUid()), LegacyJei.Recipe.class);
        var bg = legacy.getBackground();
        this.width = bg != null ? bg.getWidth() : 160;
        this.height = bg != null ? bg.getHeight() : 60;
    }

    static String path(String legacyUid) {
        return legacyUid.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_");
    }

    @Override public IRecipeType<LegacyJei.Recipe> getRecipeType() { return type; }
    @Override public Component getTitle() { return Component.literal(legacy.getTitle()); }
    @Override public int getWidth() { return width; }
    @Override public int getHeight() { return height; }
    @Override public IDrawable getIcon() { return null; } // JEI then shows the first catalyst (IC2's own icons are null too)

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, LegacyJei.Recipe recipe, IFocusGroup focuses) {
        LegacyJei.Layout layout = LegacyJei.layout(recipe);
        for (var e : layout.items.entrySet()) {
            var s = e.getValue();
            // JEI 4 slot positions are the 18px slot's corner; modern ones the 16px item's, one pixel in.
            var slot = builder.addSlot(s.input ? RecipeIngredientRole.INPUT : RecipeIngredientRole.OUTPUT, s.x + 1, s.y + 1);
            slot.addItemStacks(s.all.stream().map(LegacyStacks::toModern).filter(st -> !st.isEmpty()).toList());
            tooltip(slot, e.getKey(), s);
        }
        // fluid slots: real JEI fluid slots for fluids with a modern counterpart (D20 fluid bridge); others are drawn by draw()
        for (var e : layout.fluids.entrySet()) {
            var s = e.getValue();
            if (s.all.isEmpty() || !s.all.stream().allMatch(f -> LegacyFluids.modern(f.getFluid()) != null)) continue;
            var slot = builder.addSlot(s.input ? RecipeIngredientRole.INPUT : RecipeIngredientRole.OUTPUT, s.x, s.y)
                    .setFluidRenderer(Math.max(1, s.capacity), false, s.width, s.height);
            for (var f : s.all) slot.addFluidStack(LegacyFluids.modern(f.getFluid()), f.amount);
            tooltip(slot, e.getKey(), s);
        }
    }

    /** The mod's own tooltip callbacks on a modern slot. JEI 4 handed them the finished lines, the mod's name last. */
    private <T> void tooltip(mezz.jei.api.gui.builder.IRecipeSlotBuilder slot, int index, LegacyJei.Slot<T> s) {
        // shortcut: the callback gets the slot's first alternative, not the one on show; map it back if a mod's cycling slot needs it
        if (s.getDisplayedIngredient() != null) slot.addRichTooltipCallback((view, tooltip) -> {
            var before = java.util.List.copyOf(tooltip.getLines());
            var lines = before.stream().map(l -> l.left().map(net.minecraft.network.chat.FormattedText::getString).orElse("")).toList();
            var after = changed(s, index, lines);
            if (after.equals(lines)) return;
            tooltip.clear();
            for (String l : after) {
                int was = l.isEmpty() ? -1 : lines.indexOf(l);
                tooltip.add(was >= 0 ? before.get(was).left().orElseThrow() : Component.literal(l));
            }
        });
    }

    private <T> java.util.List<String> changed(LegacyJei.Slot<T> s, int index, java.util.List<String> lines) {
        try {
            return s.tooltip(index, s.getDisplayedIngredient(), lines);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.debug("legacy JEI category {}: a tooltip callback failed", legacy.getUid(), e);
            return lines;
        }
    }

    private final java.util.Map<LegacyJei.Recipe, LegacyJei.Layout> layouts = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    /** The legacy layout of a recipe, made once (draw and tooltips ask every frame). */
    private LegacyJei.Layout layout(LegacyJei.Recipe r) { return layouts.computeIfAbsent(r, LegacyJei::layout); }

    /** Fluid slots as JEI 4 drew them: the fluid's still texture, tinted with its colour, filled from the bottom by amount / capacity. */
    private static void drawFluids(LegacyJei.Layout layout, legacybridge.v1122.net.minecraft.client.Minecraft mc) {
        for (var s : layout.fluids.values()) {
            var stack = s.getDisplayedIngredient();
            if (stack == null || stack.getFluid() == null || stack.getFluid().getStill(stack) == null || LegacyFluids.modern(stack.getFluid()) != null) continue; // JEI draws those
            var sprite = mc.func_147117_R().func_110572_b(stack.getFluid().getStill(stack).toString());
            if (sprite == null) continue;
            int filled = s.capacity > 0 ? Math.max(1, Math.min(s.height, stack.amount * s.height / s.capacity)) : s.height;
            int argb = stack.getFluid().getColor(stack);
            mc.func_110434_K().func_110577_a(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap.field_110575_b);
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179131_c((argb >> 16 & 255) / 255F, (argb >> 8 & 255) / 255F, (argb & 255) / 255F, 1F);
            var gui = new legacybridge.v1122.net.minecraft.client.gui.Gui();
            for (int y = 0; y < filled; y += 16)
                for (int x = 0; x < s.width; x += 16)
                    gui.func_175175_a(s.x + x, s.y + s.height - Math.min(filled, y + 16), sprite, Math.min(16, s.width - x), Math.min(16, filled - y));
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179131_c(1F, 1F, 1F, 1F);
        }
    }

    @Override
    public void getTooltip(mezz.jei.api.gui.builder.ITooltipBuilder tooltip, LegacyJei.Recipe recipe, IRecipeSlotsView slots, double mouseX, double mouseY) {
        for (var e : layout(recipe).fluids.entrySet()) {
            var s = e.getValue();
            var stack = s.getDisplayedIngredient();
            if (stack == null || LegacyFluids.modern(stack.getFluid()) != null || mouseX < s.x || mouseY < s.y || mouseX >= s.x + s.width || mouseY >= s.y + s.height) continue;
            for (String l : changed(s, e.getKey(), java.util.List.of(stack.getLocalizedName(), "\u00a77" + stack.amount + " mB"))) tooltip.add(Component.literal(l));
        }
    }

    @Override
    public void draw(LegacyJei.Recipe recipe, IRecipeSlotsView slots, GuiGraphicsExtractor g, double mouseX, double mouseY) {
        if (drawFailed) return;
        var previous = NeoForgeBackend.guiDraw;
        DRAW.g = g;
        NeoForgeBackend.guiDraw = DRAW;
        try {
            var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
            var bg = legacy.getBackground();
            if (bg != null) bg.draw(mc, 0, 0);
            drawFluids(layout(recipe), mc);
            legacy.drawExtras(mc);
            recipe.wrapper().drawInfo(mc, width, height, (int) mouseX, (int) mouseY);
        } catch (RuntimeException | LinkageError e) {
            drawFailed = true;
            LegacyBridgeMod.LOG.error("legacy JEI category {} failed to draw; showing its slots only from now on", legacy.getUid(), e);
        } finally {
            NeoForgeBackend.guiDraw = previous;
            DRAW.g = null;
        }
    }

    static ItemStack modern(Object legacyIngredient) {
        return legacyIngredient instanceof legacybridge.v1122.net.minecraft.item.ItemStack s ? LegacyStacks.toModern(s) : ItemStack.EMPTY;
    }
}
