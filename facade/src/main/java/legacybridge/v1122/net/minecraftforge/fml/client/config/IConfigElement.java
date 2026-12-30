// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.client.config;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IConfigElement {
    default boolean isProperty() {
        legacybridge.facade.Stub.hit("IConfigElement.isProperty()Z");
        return false;
    }
    default java.lang.String getLanguageKey() {
        legacybridge.facade.Stub.hit("IConfigElement.getLanguageKey()Ljava/lang/String;");
        return null;
    }
    default java.util.List getChildElements() {
        legacybridge.facade.Stub.hit("IConfigElement.getChildElements()Ljava/util/List;");
        return null;
    }
    default boolean isList() {
        legacybridge.facade.Stub.hit("IConfigElement.isList()Z");
        return false;
    }
    default java.lang.Object[] getDefaults() {
        legacybridge.facade.Stub.hit("IConfigElement.getDefaults()[Ljava/lang/Object;");
        return null;
    }
    default boolean requiresMcRestart() {
        legacybridge.facade.Stub.hit("IConfigElement.requiresMcRestart()Z");
        return false;
    }
    default java.lang.Object get() {
        legacybridge.facade.Stub.hit("IConfigElement.get()Ljava/lang/Object;");
        return null;
    }
    default java.lang.Object[] getList() {
        legacybridge.facade.Stub.hit("IConfigElement.getList()[Ljava/lang/Object;");
        return null;
    }
    default void set(java.lang.Object[] p0) {
        legacybridge.facade.Stub.hit("IConfigElement.set([Ljava/lang/Object;)V");
    }
    default java.util.regex.Pattern getValidationPattern() {
        legacybridge.facade.Stub.hit("IConfigElement.getValidationPattern()Ljava/util/regex/Pattern;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    default boolean requiresWorldRestart() {
        legacybridge.facade.Stub.hit("IConfigElement.requiresWorldRestart()Z");
        return false;
    }
}
