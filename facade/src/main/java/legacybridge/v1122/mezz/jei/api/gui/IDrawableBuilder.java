package legacybridge.v1122.mezz.jei.api.gui;

/** JEI 4.15's drawable builder. shortcut: only the texture size is kept, nothing else is configurable yet. */
public interface IDrawableBuilder {
    IDrawableBuilder setTextureSize(int textureWidth, int textureHeight);
    IDrawableStatic build();
}
