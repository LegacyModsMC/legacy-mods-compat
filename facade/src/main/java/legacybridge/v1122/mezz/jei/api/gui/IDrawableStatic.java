package legacybridge.v1122.mezz.jei.api.gui;

public interface IDrawableStatic extends IDrawable {
    /** Draws with the given number of pixels cut off each edge. */
    void draw(legacybridge.v1122.net.minecraft.client.Minecraft minecraft, int xOffset, int yOffset, int maskTop, int maskBottom, int maskLeft, int maskRight);
}
