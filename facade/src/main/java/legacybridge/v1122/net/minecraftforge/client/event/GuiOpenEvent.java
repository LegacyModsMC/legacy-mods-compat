// Started as a GENERATED STUB (tools/stubgen); as Forge 1.12.2: a window is about to open, and a mod may put its own in its place.
package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.client.gui.GuiScreen;

/** shortcut: only posted for legacy container windows; add the game's own screens when a mod needs one (the Aether's loading screen). */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class GuiOpenEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private GuiScreen gui;
    protected GuiOpenEvent() {}
    public GuiOpenEvent(GuiScreen gui) { this.gui = gui; }
    public GuiScreen getGui() { return gui; }
    public void setGui(GuiScreen gui) { this.gui = gui; }
}
