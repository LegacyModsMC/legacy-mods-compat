package legacybridge.v1122.net.minecraftforge.fml.client.config;

public class GuiEditArrayEntries extends legacybridge.v1122.net.minecraft.client.gui.GuiListExtended {
    public java.util.List listEntries;
    protected GuiEditArrayEntries() {}

    public static class BaseEntry implements GuiEditArrayEntries.IArrayEntry {
        public GuiEditArray owningScreen;
        public GuiEditArrayEntries owningEntryList;
        public IConfigElement configElement;
        public boolean isValidValue;
        public boolean isValidated;
        protected BaseEntry() {}
    }

    public interface IArrayEntry extends legacybridge.v1122.net.minecraft.client.gui.GuiListExtended.IGuiListEntry {
    }

    public static class StringEntry extends GuiEditArrayEntries.BaseEntry {
        public legacybridge.v1122.net.minecraft.client.gui.GuiTextField textFieldValue;
        public StringEntry(GuiEditArray p0, GuiEditArrayEntries p1, IConfigElement p2, Object p3) {
            legacybridge.facade.Stub.hit("GuiEditArrayEntries$StringEntry.<init>(Lnet/minecraftforge/fml/client/config/GuiEditArray;Lnet/minecraftforge/fml/client/config/GuiEditArrayEntries;Lnet/minecraftforge/fml/client/config/IConfigElement;Ljava/lang/Object;)V");
        }
        public Object getValue() {
            legacybridge.facade.Stub.hit("GuiEditArrayEntries$StringEntry.getValue()Ljava/lang/Object;");
            return null;
        }
        protected StringEntry() {}
    }
}
