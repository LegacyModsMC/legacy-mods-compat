package legacybridge.v1122.mezz.jei.api.gui;

/** JEI 4: a window's extra areas (side tabs) that JEI's item list keeps clear of. */
public interface IAdvancedGuiHandler<T extends legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer> {
    Class<T> getGuiContainerClass();
    default java.util.List<java.awt.Rectangle> getGuiExtraAreas(T guiContainer) { return null; }
    default Object getIngredientUnderMouse(T guiContainer, int mouseX, int mouseY) { return null; }
}
