package legacybridge.v1122.mezz.jei.api.gui;

public interface IDrawable {
    int getWidth();
    int getHeight();
    default void draw(legacybridge.v1122.net.minecraft.client.Minecraft minecraft) { draw(minecraft, 0, 0); }
    void draw(legacybridge.v1122.net.minecraft.client.Minecraft minecraft, int xOffset, int yOffset);
}
