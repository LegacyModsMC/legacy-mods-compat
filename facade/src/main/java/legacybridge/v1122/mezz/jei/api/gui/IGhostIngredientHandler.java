package legacybridge.v1122.mezz.jei.api.gui;

import legacybridge.v1122.net.minecraft.client.gui.GuiScreen;

/** JEI 4.15's drag-and-drop of ingredients into a screen. shortcut: accepted at registration, never asked (no drag target in the bridge yet). */
public interface IGhostIngredientHandler<T extends GuiScreen> {
    <I> java.util.List<Target<I>> getTargets(T gui, I ingredient, boolean doStart);
    void onComplete();

    interface Target<I> {
        java.awt.Rectangle getArea();
        void accept(I ingredient);
    }
}
