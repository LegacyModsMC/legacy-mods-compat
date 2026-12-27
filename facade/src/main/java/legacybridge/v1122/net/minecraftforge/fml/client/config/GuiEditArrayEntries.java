// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.client.config;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiEditArrayEntries extends legacybridge.v1122.net.minecraft.client.gui.GuiListExtended {
    public java.util.List listEntries;
    public legacybridge.v1122.net.minecraft.client.Minecraft getMC() {
        legacybridge.facade.Stub.hit("GuiEditArrayEntries.getMC()Lnet/minecraft/client/Minecraft;");
        return null;
    }
    protected GuiEditArrayEntries() {}

    public static class BaseEntry implements legacybridge.v1122.net.minecraftforge.fml.client.config.GuiEditArrayEntries.IArrayEntry {
        public legacybridge.v1122.net.minecraftforge.fml.client.config.GuiEditArray owningScreen;
        public legacybridge.v1122.net.minecraftforge.fml.client.config.GuiEditArrayEntries owningEntryList;
        public legacybridge.v1122.net.minecraftforge.fml.client.config.IConfigElement configElement;
        public boolean isValidValue;
        public boolean isValidated;
        public void drawToolTip(int p0, int p1) {
            legacybridge.facade.Stub.hit("GuiEditArrayEntries$BaseEntry.drawToolTip(II)V");
        }
        protected BaseEntry() {}
    }

    public interface IArrayEntry extends legacybridge.v1122.net.minecraft.client.gui.GuiListExtended.IGuiListEntry {
    }

    public static class StringEntry extends legacybridge.v1122.net.minecraftforge.fml.client.config.GuiEditArrayEntries.BaseEntry {
        public legacybridge.v1122.net.minecraft.client.gui.GuiTextField textFieldValue;
        public StringEntry(legacybridge.v1122.net.minecraftforge.fml.client.config.GuiEditArray p0, legacybridge.v1122.net.minecraftforge.fml.client.config.GuiEditArrayEntries p1, legacybridge.v1122.net.minecraftforge.fml.client.config.IConfigElement p2, java.lang.Object p3) {
            legacybridge.facade.Stub.hit("GuiEditArrayEntries$StringEntry.<init>(Lnet/minecraftforge/fml/client/config/GuiEditArray;Lnet/minecraftforge/fml/client/config/GuiEditArrayEntries;Lnet/minecraftforge/fml/client/config/IConfigElement;Ljava/lang/Object;)V");
        }
        public void keyTyped(char p0, int p1) {
            legacybridge.facade.Stub.hit("GuiEditArrayEntries$StringEntry.keyTyped(CI)V");
        }
        public void updateCursorCounter() {
            legacybridge.facade.Stub.hit("GuiEditArrayEntries$StringEntry.updateCursorCounter()V");
        }
        public void mouseClicked(int p0, int p1, int p2) {
            legacybridge.facade.Stub.hit("GuiEditArrayEntries$StringEntry.mouseClicked(III)V");
        }
        public java.lang.Object getValue() {
            legacybridge.facade.Stub.hit("GuiEditArrayEntries$StringEntry.getValue()Ljava/lang/Object;");
            return null;
        }
        protected StringEntry() {}
    }
}
