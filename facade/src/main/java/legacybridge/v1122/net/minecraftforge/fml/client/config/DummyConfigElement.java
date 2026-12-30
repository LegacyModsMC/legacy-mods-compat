// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.client.config;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DummyConfigElement implements legacybridge.v1122.net.minecraftforge.fml.client.config.IConfigElement {
    public java.lang.String name;
    public java.lang.Object value;
    public java.lang.Object[] values;
    public DummyConfigElement(java.lang.String p0, java.lang.Object p1, legacybridge.v1122.net.minecraftforge.fml.client.config.ConfigGuiType p2, java.lang.String p3) {
        legacybridge.facade.Stub.hit("DummyConfigElement.<init>(Ljava/lang/String;Ljava/lang/Object;Lnet/minecraftforge/fml/client/config/ConfigGuiType;Ljava/lang/String;)V");
    }
    public legacybridge.v1122.net.minecraftforge.fml.client.config.IConfigElement setConfigEntryClass(java.lang.Class p0) {
        legacybridge.facade.Stub.hit("DummyConfigElement.setConfigEntryClass(Ljava/lang/Class;)Lnet/minecraftforge/fml/client/config/IConfigElement;");
        return null;
    }
    public legacybridge.v1122.net.minecraftforge.fml.client.config.IConfigElement setArrayEntryClass(java.lang.Class p0) {
        legacybridge.facade.Stub.hit("DummyConfigElement.setArrayEntryClass(Ljava/lang/Class;)Lnet/minecraftforge/fml/client/config/IConfigElement;");
        return null;
    }
    public java.lang.String getLanguageKey() {
        legacybridge.facade.Stub.hit("DummyConfigElement.getLanguageKey()Ljava/lang/String;");
        return null;
    }
    public void setToDefault() {
        legacybridge.facade.Stub.hit("DummyConfigElement.setToDefault()V");
    }
    public java.lang.Object[] getList() {
        legacybridge.facade.Stub.hit("DummyConfigElement.getList()[Ljava/lang/Object;");
        return null;
    }
    public void set(java.lang.Object[] p0) {
        legacybridge.facade.Stub.hit("DummyConfigElement.set([Ljava/lang/Object;)V");
    }
    protected DummyConfigElement() {}

    public static class DummyCategoryElement extends legacybridge.v1122.net.minecraftforge.fml.client.config.DummyConfigElement {
        public DummyCategoryElement(java.lang.String p0, java.lang.String p1, java.util.List p2) {
            legacybridge.facade.Stub.hit("DummyConfigElement$DummyCategoryElement.<init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V");
        }
        public DummyCategoryElement(java.lang.String p0, java.lang.String p1, java.util.List p2, java.lang.Class p3) {
            this(p0, p1, p2);
            configEntryClass = p3;
        }
        protected DummyCategoryElement() {}
    }

    public static class DummyListElement extends legacybridge.v1122.net.minecraftforge.fml.client.config.DummyConfigElement {
        public DummyListElement(java.lang.String p0, java.lang.Object[] p1, legacybridge.v1122.net.minecraftforge.fml.client.config.ConfigGuiType p2, java.lang.String p3, java.util.regex.Pattern p4) {
            legacybridge.facade.Stub.hit("DummyConfigElement$DummyListElement.<init>(Ljava/lang/String;[Ljava/lang/Object;Lnet/minecraftforge/fml/client/config/ConfigGuiType;Ljava/lang/String;Ljava/util/regex/Pattern;)V");
        }
        protected DummyListElement() {}
    }
    // ---- added by tools/stubgen --merge
    public boolean isProperty;
    public java.util.List childElements;
    public java.lang.Class configEntryClass;
    // ---- added by tools/stubgen --merge
    public java.lang.String getComment() {
        legacybridge.facade.Stub.hit("DummyConfigElement.getComment()Ljava/lang/String;");
        return null;
    }
}
