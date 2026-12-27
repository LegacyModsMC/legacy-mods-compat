// Started as a GENERATED STUB (tools/stubgen); as Forge 1.12.2: a window is about to open, and a mod may put its own in its place.
package legacybridge.v1122.net.minecraftforge.client.event;

/** shortcut: only posted for legacy container windows; add the game's own screens when a mod needs one (the Aether's loading screen). */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiOpenEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui;
    protected GuiOpenEvent() {}
    public GuiOpenEvent(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui) { this.gui = gui; }
    public legacybridge.v1122.net.minecraft.client.gui.GuiScreen getGui() { return gui; }
    public void setGui(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui) { this.gui = gui; }
}
