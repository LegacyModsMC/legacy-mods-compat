// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.client.config;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiConfigEntries extends legacybridge.v1122.net.minecraft.client.gui.GuiListExtended {
    protected GuiConfigEntries() {}

    public static class CategoryEntry extends legacybridge.v1122.net.minecraftforge.fml.client.config.GuiConfigEntries.ListEntryBase {
        public legacybridge.v1122.net.minecraft.client.gui.GuiScreen childScreen;
        public CategoryEntry(legacybridge.v1122.net.minecraftforge.fml.client.config.GuiConfig p0, legacybridge.v1122.net.minecraftforge.fml.client.config.GuiConfigEntries p1, legacybridge.v1122.net.minecraftforge.fml.client.config.IConfigElement p2) {
            legacybridge.facade.Stub.hit("GuiConfigEntries$CategoryEntry.<init>(Lnet/minecraftforge/fml/client/config/GuiConfig;Lnet/minecraftforge/fml/client/config/GuiConfigEntries;Lnet/minecraftforge/fml/client/config/IConfigElement;)V");
        }
        protected legacybridge.v1122.net.minecraft.client.gui.GuiScreen buildChildScreen() {
            legacybridge.facade.Stub.hit("GuiConfigEntries$CategoryEntry.buildChildScreen()Lnet/minecraft/client/gui/GuiScreen;");
            return null;
        }
        public boolean isDefault() {
            legacybridge.facade.Stub.hit("GuiConfigEntries$CategoryEntry.isDefault()Z");
            return false;
        }
        public void setToDefault() {
            legacybridge.facade.Stub.hit("GuiConfigEntries$CategoryEntry.setToDefault()V");
        }
        public boolean saveConfigElement() {
            legacybridge.facade.Stub.hit("GuiConfigEntries$CategoryEntry.saveConfigElement()Z");
            return false;
        }
        public boolean isChanged() {
            legacybridge.facade.Stub.hit("GuiConfigEntries$CategoryEntry.isChanged()Z");
            return false;
        }
        public void undoChanges() {
            legacybridge.facade.Stub.hit("GuiConfigEntries$CategoryEntry.undoChanges()V");
        }
        public boolean enabled() {
            legacybridge.facade.Stub.hit("GuiConfigEntries$CategoryEntry.enabled()Z");
            return false;
        }
        protected CategoryEntry() {}
    }

    public interface IConfigEntry extends legacybridge.v1122.net.minecraft.client.gui.GuiListExtended.IGuiListEntry {
    }

    public static abstract class ListEntryBase implements legacybridge.v1122.net.minecraftforge.fml.client.config.GuiConfigEntries.IConfigEntry {
        public legacybridge.v1122.net.minecraftforge.fml.client.config.GuiConfig owningScreen;
        public legacybridge.v1122.net.minecraftforge.fml.client.config.IConfigElement configElement;
        protected ListEntryBase() {}
    }
}
