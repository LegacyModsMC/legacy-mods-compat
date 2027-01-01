package legacybridge.v1122.net.minecraftforge.fml.client.config;

public class GuiConfigEntries extends legacybridge.v1122.net.minecraft.client.gui.GuiListExtended {
    protected GuiConfigEntries() {}

    public static class CategoryEntry extends GuiConfigEntries.ListEntryBase {
        public legacybridge.v1122.net.minecraft.client.gui.GuiScreen childScreen;
        public CategoryEntry(GuiConfig p0, GuiConfigEntries p1, IConfigElement p2) {
            legacybridge.facade.Stub.hit("GuiConfigEntries$CategoryEntry.<init>(Lnet/minecraftforge/fml/client/config/GuiConfig;Lnet/minecraftforge/fml/client/config/GuiConfigEntries;Lnet/minecraftforge/fml/client/config/IConfigElement;)V");
        }
        protected CategoryEntry() {}
    }

    public interface IConfigEntry extends legacybridge.v1122.net.minecraft.client.gui.GuiListExtended.IGuiListEntry {
    }

    public static abstract class ListEntryBase implements GuiConfigEntries.IConfigEntry {
        public GuiConfig owningScreen;
        public IConfigElement configElement;
        protected ListEntryBase() {}
    }
}
