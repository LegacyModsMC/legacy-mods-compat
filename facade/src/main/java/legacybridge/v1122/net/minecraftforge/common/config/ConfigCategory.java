// Started as a GENERATED STUB (tools/stubgen); hand-implemented as a port of Forge 1.12.2 (14.23.5.2847).
package legacybridge.v1122.net.minecraftforge.common.config;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** A named group of properties (sorted by key, as Forge's TreeMap), possibly nested in a parent category. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ConfigCategory implements Map<String, Property> {
    private String name;
    private String comment;
    private String languagekey;
    private final ArrayList<ConfigCategory> children = new ArrayList<>();
    private final Map<String, Property> properties = new TreeMap<>();
    private boolean changed = false;
    private boolean requiresWorldRestart = false;
    private boolean showInGui = true;
    private boolean requiresMcRestart = false;
    private Class customEntryClass = null;
    private List<String> propertyOrder = null;
    public final ConfigCategory parent;

    public ConfigCategory(String name) { this(name, null); }

    public ConfigCategory(String name, ConfigCategory parent) {
        this.name = name;
        this.parent = parent;
        if (parent != null) parent.children.add(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ConfigCategory) {
            ConfigCategory cat = (ConfigCategory) obj;
            return name.equals(cat.name) && children.equals(cat.children);
        }
        return false;
    }

    // Forge didn't override hashCode; identity hash keeps HashSet/HashMap use as it was there.
    @Override
    public int hashCode() { return System.identityHashCode(this); }

    public String getName() { return name; }
    public String getQualifiedName() { return getQualifiedName(name, parent); }
    public static String getQualifiedName(String name, ConfigCategory parent) {
        return parent == null ? name : parent.getQualifiedName() + Configuration.CATEGORY_SPLITTER + name;
    }
    public ConfigCategory getFirstParent() { return parent == null ? this : parent.getFirstParent(); }
    public boolean isChild() { return parent != null; }

    public Map<String, Property> getValues() { return Collections.unmodifiableMap(new TreeMap<>(properties)); }

    /** Properties in the order set by setPropertyOrder (which, as in Forge, leaves out keys not in it), else by key. */
    public List<Property> getOrderedValues() {
        if (propertyOrder == null) return List.copyOf(properties.values());
        List<Property> out = new ArrayList<>();
        for (String key : propertyOrder) if (properties.containsKey(key)) out.add(properties.get(key));
        return Collections.unmodifiableList(out);
    }

    public ConfigCategory setConfigEntryClass(Class clazz) { this.customEntryClass = clazz; return this; }
    public Class getConfigEntryClass() { return customEntryClass; }
    public ConfigCategory setLanguageKey(String languagekey) { this.languagekey = languagekey; return this; }
    public String getLanguagekey() { return languagekey != null ? languagekey : getQualifiedName(); }
    public void setComment(String comment) { this.comment = comment; }
    public String getComment() { return comment; }
    public ConfigCategory setRequiresWorldRestart(boolean requiresWorldRestart) { this.requiresWorldRestart = requiresWorldRestart; return this; }
    public boolean requiresWorldRestart() { return requiresWorldRestart; }
    public ConfigCategory setShowInGui(boolean showInGui) { this.showInGui = showInGui; return this; }
    public boolean showInGui() { return showInGui; }
    public ConfigCategory setRequiresMcRestart(boolean requiresMcRestart) { this.requiresMcRestart = this.requiresWorldRestart = requiresMcRestart; return this; }
    public boolean requiresMcRestart() { return requiresMcRestart; }

    public ConfigCategory setPropertyOrder(List<String> propertyOrder) {
        this.propertyOrder = propertyOrder;
        for (String s : properties.keySet()) if (!propertyOrder.contains(s)) propertyOrder.add(s);
        return this;
    }
    public List<String> getPropertyOrder() {
        return propertyOrder != null ? List.copyOf(propertyOrder) : List.copyOf(properties.keySet());
    }

    public boolean containsKey(String key) { return properties.containsKey(key); }
    public Property get(String key) { return properties.get(key); }

    // ---- writing, in Forge's .cfg text format

    private void write(BufferedWriter out, String... data) throws IOException { write(out, true, data); }

    private void write(BufferedWriter out, boolean newLine, String... data) throws IOException {
        for (String s : data) out.write(s);
        if (newLine) out.write(Configuration.NEW_LINE);
    }

    public void write(BufferedWriter out, int indent) throws IOException {
        String pad0 = getIndent(indent), pad1 = getIndent(indent + 1), pad2 = getIndent(indent + 2);
        if (comment != null && !comment.isEmpty()) {
            write(out, pad0, Configuration.COMMENT_SEPARATOR);
            write(out, pad0, "# ", name);
            write(out, pad0, "#--------------------------------------------------------------------------------------------------------#");
            for (String line : comment.split("\r?\n", -1)) write(out, pad0, "# ", line);
            write(out, pad0, Configuration.COMMENT_SEPARATOR, Configuration.NEW_LINE);
        }
        write(out, pad0, Configuration.quoteName(name), " {");
        List<Property> props = getOrderedValues();
        for (int x = 0; x < props.size(); x++) {
            Property prop = props.get(x);
            if (prop.getComment() != null && !prop.getComment().isEmpty()) {
                if (x != 0) out.newLine();
                for (String line : prop.getComment().split("\r?\n", -1)) write(out, pad1, "# ", line);
            }
            String propName = Configuration.quoteName(prop.getName());
            if (prop.isList()) {
                write(out, pad1, String.valueOf(prop.getType().getID()), ":", propName, " <");
                for (String line : prop.getStringList()) write(out, pad2, line);
                write(out, pad1, " >");
            } else if (prop.getType() == null) {
                write(out, pad1, propName, "=", prop.getString());
            } else {
                write(out, pad1, String.valueOf(prop.getType().getID()), ":", propName, "=", prop.getString());
            }
        }
        if (!children.isEmpty()) out.newLine();
        for (ConfigCategory child : children) child.write(out, indent + 1);
        write(out, pad0, "}", Configuration.NEW_LINE);
    }

    public String getIndent(int indent) { return "    ".repeat(Math.max(0, indent)); }

    public boolean hasChanged() {
        if (changed) return true;
        for (Property prop : properties.values()) if (prop.hasChanged()) return true;
        return false;
    }

    void resetChangedState() {
        changed = false;
        for (Property prop : properties.values()) prop.resetChangedState();
    }

    // ---- Map, backed by the sorted property map

    @Override public int size() { return properties.size(); }
    @Override public boolean isEmpty() { return properties.isEmpty(); }
    @Override public boolean containsKey(Object key) { return properties.containsKey(key); }
    @Override public boolean containsValue(Object value) { return properties.containsValue(value); }
    @Override public Property get(Object key) { return properties.get(key); }

    @Override
    public Property put(String key, Property value) {
        changed = true;
        if (propertyOrder != null && !propertyOrder.contains(key)) propertyOrder.add(key);
        return properties.put(key, value);
    }

    @Override
    public Property remove(Object key) {
        changed = true;
        return properties.remove(key);
    }

    @Override
    public void putAll(Map<? extends String, ? extends Property> m) {
        changed = true;
        if (propertyOrder != null) for (String key : m.keySet()) if (!propertyOrder.contains(key)) propertyOrder.add(key);
        properties.putAll(m);
    }

    @Override
    public void clear() {
        changed = true;
        properties.clear();
    }

    @Override public Set<String> keySet() { return properties.keySet(); }
    @Override public Collection<Property> values() { return properties.values(); }
    @Override public Set<Map.Entry<String, Property>> entrySet() { return Collections.unmodifiableSet(new LinkedHashSet<>(properties.entrySet())); }

    public Set<ConfigCategory> getChildren() { return Collections.unmodifiableSet(new LinkedHashSet<>(children)); }

    public void removeChild(ConfigCategory child) {
        if (children.remove(child)) changed = true;
    }
}
