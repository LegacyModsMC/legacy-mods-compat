package legacybridge.v1122.net.minecraftforge.fml.client.config;

import java.util.List;
import legacybridge.facade.Stub;

public class DummyConfigElement implements IConfigElement {
    public String name;
    public Object value;
    public Object[] values;
    public DummyConfigElement(String p0, Object p1, ConfigGuiType p2, String p3) {
        Stub.hit("DummyConfigElement.<init>(Ljava/lang/String;Ljava/lang/Object;Lnet/minecraftforge/fml/client/config/ConfigGuiType;Ljava/lang/String;)V");
    }
    public void set(Object[] p0) {
        Stub.hit("DummyConfigElement.set([Ljava/lang/Object;)V");
    }
    protected DummyConfigElement() {}

    public static class DummyCategoryElement extends DummyConfigElement {
        public DummyCategoryElement(String p0, String p1, List p2) {
            Stub.hit("DummyConfigElement$DummyCategoryElement.<init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V");
        }
        public DummyCategoryElement(String p0, String p1, List p2, Class p3) {
            this(p0, p1, p2);
            configEntryClass = p3;
        }
        protected DummyCategoryElement() {}
    }

    public static class DummyListElement extends DummyConfigElement {
        public DummyListElement(String p0, Object[] p1, ConfigGuiType p2, String p3, java.util.regex.Pattern p4) {
            Stub.hit("DummyConfigElement$DummyListElement.<init>(Ljava/lang/String;[Ljava/lang/Object;Lnet/minecraftforge/fml/client/config/ConfigGuiType;Ljava/lang/String;Ljava/util/regex/Pattern;)V");
        }
        protected DummyListElement() {}
    }
    public boolean isProperty;
    public List childElements;
    public Class configEntryClass;
}
