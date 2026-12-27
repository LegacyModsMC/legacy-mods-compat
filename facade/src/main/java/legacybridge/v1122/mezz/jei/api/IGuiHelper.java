package legacybridge.v1122.mezz.jei.api;

import legacybridge.v1122.mezz.jei.api.gui.IDrawableAnimated;
import legacybridge.v1122.mezz.jei.api.gui.IDrawableStatic;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public interface IGuiHelper {
    /** A 256x256 texture's region. */
    IDrawableStatic createDrawable(ResourceLocation resourceLocation, int u, int v, int width, int height);
    IDrawableStatic createDrawable(ResourceLocation resourceLocation, int u, int v, int width, int height, int textureWidth, int textureHeight);
    IDrawableStatic createDrawable(ResourceLocation resourceLocation, int u, int v, int width, int height, int paddingTop, int paddingBottom, int paddingLeft, int paddingRight);
    /** An empty area of the given size (a category's background). */
    IDrawableStatic createBlankDrawable(int width, int height);
    IDrawableAnimated createAnimatedDrawable(IDrawableStatic drawable, int ticksPerCycle, IDrawableAnimated.StartDirection startDirection, boolean inverted);
    legacybridge.v1122.mezz.jei.api.gui.ITickTimer createTickTimer(int ticksPerCycle, int maxValue, boolean countDown);
    default legacybridge.v1122.mezz.jei.api.gui.IDrawable createDrawableIngredient(Object ingredient) { return createBlankDrawable(16, 16); }
    default legacybridge.v1122.mezz.jei.api.gui.ICraftingGridHelper createCraftingGridHelper(int craftInputSlot1, int craftOutputSlot) { return new legacybridge.v1122.mezz.jei.api.gui.ICraftingGridHelper() {}; }
    /** JEI 4.15's builder (ProjectEX's alchemy table category). */
    legacybridge.v1122.mezz.jei.api.gui.IDrawableBuilder drawableBuilder(ResourceLocation resourceLocation, int u, int v, int width, int height);
}
