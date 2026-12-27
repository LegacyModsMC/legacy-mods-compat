// Started as a GENERATED STUB (tools/stubgen); data side of Forge 1.12.2's ConfigElement.
package legacybridge.v1122.net.minecraftforge.common.config;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Wraps a category or a property for Forge's config GUI.
 * shortcut: only the data accessors are real (mods build these for their config screen factory); the GUI
 * config screens themselves aren't bridged, upgrade with GuiConfig when a mod's config screen is wanted in game.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ConfigElement implements legacybridge.v1122.net.minecraftforge.fml.client.config.IConfigElement {
    private Property prop;
    private ConfigCategory category;
    private final boolean isProperty;

    public ConfigElement(ConfigCategory category) {
        this.category = category;
        this.isProperty = false;
    }

    public ConfigElement(Property prop) {
        this.prop = prop;
        this.isProperty = true;
    }

    /** Elements for the category's properties then its child categories, as Forge's GUI lists them. */
    public java.util.List getChildElements() {
        if (isProperty) return null;
        List out = new ArrayList();
        for (Property p : category.getOrderedValues()) {
            ConfigElement e = new ConfigElement(p);
            if (e.showInGui()) out.add(e);
        }
        for (ConfigCategory c : category.getChildren()) if (c.showInGui()) out.add(new ConfigElement(c));
        return out;
    }

    public String getName() { return isProperty ? prop.getName() : category.getName(); }
    public boolean isProperty() { return isProperty; }
    public String getComment() { return isProperty ? prop.getComment() : category.getComment(); }
    public String getLanguageKey() { return isProperty ? prop.getLanguageKey() : category.getLanguagekey(); }
    public boolean isList() { return isProperty && prop.isList(); }
    public boolean isListLengthFixed() { return isProperty && prop.isListLengthFixed(); }
    public int getMaxListLength() { return isProperty ? prop.getMaxListLength() : -1; }
    public boolean isDefault() { return !isProperty || prop.isDefault(); }
    public void setToDefault() { if (isProperty) prop.setToDefault(); }
    public boolean requiresWorldRestart() { return isProperty ? prop.requiresWorldRestart() : category.requiresWorldRestart(); }
    public boolean showInGui() { return isProperty ? prop.showInGui() : category.showInGui(); }
    public boolean requiresMcRestart() { return isProperty ? prop.requiresMcRestart() : category.requiresMcRestart(); }
    public String[] getValidValues() { return isProperty ? prop.getValidValues() : null; }
    public Pattern getValidationPattern() { return isProperty ? prop.getValidationPattern() : null; }
    public Object getDefault() { return isProperty ? prop.getDefault() : null; }
    public Object[] getDefaults() { return isProperty ? prop.getDefaults() : null; }
    public Object get() { return isProperty ? prop.getString() : null; }
    public Object[] getList() { return isProperty ? prop.getStringList() : null; }
    public void set(Object value) { if (isProperty) prop.set(String.valueOf(value)); }

    public void set(Object[] aVal) {
        if (!isProperty) return;
        String[] s = new String[aVal.length];
        for (int i = 0; i < aVal.length; i++) s[i] = String.valueOf(aVal[i]);
        prop.set(s);
    }
}
