// Started as a GENERATED STUB (tools/stubgen); hand-implemented as a port of Forge 1.12.2 (14.23.5.2847).
package legacybridge.v1122.net.minecraftforge.common.config;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static legacybridge.v1122.net.minecraftforge.common.config.Property.Type.BOOLEAN;
import static legacybridge.v1122.net.minecraftforge.common.config.Property.Type.DOUBLE;
import static legacybridge.v1122.net.minecraftforge.common.config.Property.Type.INTEGER;
import static legacybridge.v1122.net.minecraftforge.common.config.Property.Type.STRING;

/**
 * 1.12.2 Forge config file, reading and writing Forge's own .cfg text format so that config files
 * from an existing 1.12.2 install keep working:
 * <pre>
 * # Configuration file
 * ~CONFIG_VERSION: 1
 *
 * general {
 *     # comment
 *     B:someFlag=true
 *     S:names &lt;
 *         a
 *         b
 *      &gt;
 *
 *     inner {
 *         I:depth=3
 *     }
 * }
 * </pre>
 * Categories are kept by qualified name ("parent.child"); a file that doesn't parse is renamed to
 * {@code <name>_<date>.errored} and a fresh one is used, as in Forge.
 * shortcut: Forge's multi-config files (START:/END: blocks via a static PARENT config) aren't supported; no target mod used them.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Configuration {
    public static final String CATEGORY_GENERAL = "general";
    public static final String CATEGORY_CLIENT = "client";
    public static final String ALLOWED_CHARS = "._-";
    public static final String DEFAULT_ENCODING = "UTF-8";
    public static final String CATEGORY_SPLITTER = ".";
    public static final String NEW_LINE = System.lineSeparator();
    public static final String COMMENT_SEPARATOR = "##########################################################################################################";
    private static final String CONFIG_VERSION_MARKER = "~CONFIG_VERSION";
    private static final Logger LOG = LogManager.getLogger("LegacyBridge");

    File file;
    private final Map<String, ConfigCategory> categories = new TreeMap<>();
    private boolean caseSensitiveCustomCategories;
    public String defaultEncoding = DEFAULT_ENCODING;
    private String fileName = null;
    public boolean isChild = false;
    private boolean changed = false;
    private String definedConfigVersion = null;
    private String loadedConfigVersion = null;

    public Configuration() {}

    /** As in 1.12.2, the constructor already loads the file. */
    public Configuration(File file) { this(file, (String) null); }

    public Configuration(File file, String configVersion) {
        this.file = file;
        this.definedConfigVersion = configVersion;
        this.fileName = file.getPath();
        try {
            load();
        } catch (Throwable e) {
            File bak = new File(file.getAbsolutePath() + "_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".errored");
            LOG.fatal("An exception occurred while loading config file {}. This file will be renamed to {} and a new config file will be generated.", file.getName(), bak.getName(), e);
            file.renameTo(bak);
            load();
        }
    }

    public Configuration(File file, String configVersion, boolean caseSensitiveCustomCategories) {
        this(file, configVersion);
        this.caseSensitiveCustomCategories = caseSensitiveCustomCategories;
    }

    public Configuration(File file, boolean caseSensitiveCustomCategories) { this(file, null, caseSensitiveCustomCategories); }

    @Override
    public String toString() { return file.getAbsolutePath(); }

    public String getDefinedConfigVersion() { return definedConfigVersion; }
    public String getLoadedConfigVersion() { return loadedConfigVersion; }

    // ---- get: booleans

    public Property get(String category, String key, boolean defaultValue) { return get(category, key, defaultValue, null); }

    public Property get(String category, String key, boolean defaultValue, String comment) {
        Property prop = get(category, key, Boolean.toString(defaultValue), comment, BOOLEAN);
        prop.setDefaultValue(Boolean.toString(defaultValue));
        if (!prop.isBooleanValue()) prop.setValue(defaultValue);
        return prop;
    }

    public Property get(String category, String key, boolean[] defaultValues) { return get(category, key, defaultValues, null); }
    public Property get(String category, String key, boolean[] defaultValues, String comment) { return get(category, key, defaultValues, comment, false, -1); }

    public Property get(String category, String key, boolean[] defaultValues, String comment, boolean isListLengthFixed, int maxListLength) {
        String[] values = new String[defaultValues.length];
        for (int i = 0; i < defaultValues.length; i++) values[i] = Boolean.toString(defaultValues[i]);
        Property prop = get(category, key, values, comment, BOOLEAN);
        prop.setDefaultValues(values);
        prop.setIsListLengthFixed(isListLengthFixed);
        prop.setMaxListLength(maxListLength);
        if (!prop.isBooleanList()) prop.setValues(values);
        return prop;
    }

    // ---- get: ints

    public Property get(String category, String key, int defaultValue) { return get(category, key, defaultValue, null, Integer.MIN_VALUE, Integer.MAX_VALUE); }
    public Property get(String category, String key, int defaultValue, String comment) { return get(category, key, defaultValue, comment, Integer.MIN_VALUE, Integer.MAX_VALUE); }

    public Property get(String category, String key, int defaultValue, String comment, int minValue, int maxValue) {
        Property prop = get(category, key, Integer.toString(defaultValue), comment, INTEGER);
        prop.setDefaultValue(Integer.toString(defaultValue));
        prop.setMinValue(minValue);
        prop.setMaxValue(maxValue);
        if (!prop.isIntValue()) prop.setValue(defaultValue);
        return prop;
    }

    public Property get(String category, String key, int[] defaultValues) { return get(category, key, defaultValues, null); }
    public Property get(String category, String key, int[] defaultValues, String comment) { return get(category, key, defaultValues, comment, Integer.MIN_VALUE, Integer.MAX_VALUE); }
    public Property get(String category, String key, int[] defaultValues, String comment, int minValue, int maxValue) { return get(category, key, defaultValues, comment, minValue, maxValue, false, -1); }

    public Property get(String category, String key, int[] defaultValues, String comment, int minValue, int maxValue, boolean isListLengthFixed, int maxListLength) {
        String[] values = new String[defaultValues.length];
        for (int i = 0; i < defaultValues.length; i++) values[i] = Integer.toString(defaultValues[i]);
        Property prop = get(category, key, values, comment, INTEGER);
        prop.setDefaultValues(values);
        prop.setMinValue(minValue);
        prop.setMaxValue(maxValue);
        prop.setIsListLengthFixed(isListLengthFixed);
        prop.setMaxListLength(maxListLength);
        if (!prop.isIntList()) prop.setValues(values);
        return prop;
    }

    // ---- get: doubles

    public Property get(String category, String key, double defaultValue) { return get(category, key, defaultValue, null); }
    public Property get(String category, String key, double defaultValue, String comment) { return get(category, key, defaultValue, comment, -Double.MAX_VALUE, Double.MAX_VALUE); }

    public Property get(String category, String key, double defaultValue, String comment, double minValue, double maxValue) {
        Property prop = get(category, key, Double.toString(defaultValue), comment, DOUBLE);
        prop.setDefaultValue(Double.toString(defaultValue));
        prop.setMinValue(minValue);
        prop.setMaxValue(maxValue);
        if (!prop.isDoubleValue()) prop.setValue(defaultValue);
        return prop;
    }

    public Property get(String category, String key, double[] defaultValues) { return get(category, key, defaultValues, null); }
    public Property get(String category, String key, double[] defaultValues, String comment) { return get(category, key, defaultValues, comment, -Double.MAX_VALUE, Double.MAX_VALUE); }
    public Property get(String category, String key, double[] defaultValues, String comment, double minValue, double maxValue) { return get(category, key, defaultValues, comment, minValue, maxValue, false, -1); }

    public Property get(String category, String key, double[] defaultValues, String comment, double minValue, double maxValue, boolean isListLengthFixed, int maxListLength) {
        String[] values = new String[defaultValues.length];
        for (int i = 0; i < defaultValues.length; i++) values[i] = Double.toString(defaultValues[i]);
        Property prop = get(category, key, values, comment, DOUBLE);
        prop.setDefaultValues(values);
        prop.setMinValue(minValue);
        prop.setMaxValue(maxValue);
        prop.setIsListLengthFixed(isListLengthFixed);
        prop.setMaxListLength(maxListLength);
        if (!prop.isDoubleList()) prop.setValues(values);
        return prop;
    }

    // ---- get: strings

    public Property get(String category, String key, String defaultValue) { return get(category, key, defaultValue, (String) null); }
    public Property get(String category, String key, String defaultValue, String comment) { return get(category, key, defaultValue, comment, STRING); }

    public Property get(String category, String key, String defaultValue, String comment, Pattern validationPattern) {
        Property prop = get(category, key, defaultValue, comment, STRING);
        prop.setValidationPattern(validationPattern);
        return prop;
    }

    public Property get(String category, String key, String defaultValue, String comment, String[] validValues) {
        Property prop = get(category, key, defaultValue, comment, STRING);
        prop.setValidValues(validValues);
        return prop;
    }

    public Property get(String category, String key, String[] defaultValues) { return get(category, key, defaultValues, null, false, -1, null); }
    public Property get(String category, String key, String[] defaultValues, String comment) { return get(category, key, defaultValues, comment, false, -1, null); }
    public Property get(String category, String key, String[] defaultValues, String comment, Pattern validationPattern) { return get(category, key, defaultValues, comment, false, -1, validationPattern); }

    public Property get(String category, String key, String[] defaultValues, String comment, boolean isListLengthFixed, int maxListLength, Pattern validationPattern) {
        Property prop = get(category, key, defaultValues, comment, STRING);
        prop.setIsListLengthFixed(isListLengthFixed);
        prop.setMaxListLength(maxListLength);
        prop.setValidationPattern(validationPattern);
        return prop;
    }

    // ---- get: the typed cores every overload ends in

    public synchronized Property get(String category, String key, String defaultValue, String comment, Property.Type type) {
        ConfigCategory cat = getCategory(normalize(category));
        Property prop;
        if (cat.containsKey(key)) {
            prop = cat.get(key);
            if (prop.getType() == null) {
                prop = new Property(prop.getName(), prop.getString(), type);
                cat.put(key, prop);
            }
        } else if (defaultValue != null) {
            prop = new Property(key, defaultValue, type);
            prop.set(defaultValue); // set marks it changed, so a new entry gets saved
            cat.put(key, prop);
        } else {
            return null;
        }
        prop.setDefaultValue(defaultValue);
        prop.setComment(comment);
        return prop;
    }

    public synchronized Property get(String category, String key, String[] defaultValues, String comment, Property.Type type) {
        ConfigCategory cat = getCategory(normalize(category));
        Property prop;
        if (cat.containsKey(key)) {
            prop = cat.get(key);
            if (prop.getType() == null) {
                prop = new Property(prop.getName(), prop.getString(), type);
                cat.put(key, prop);
            }
        } else if (defaultValues != null) {
            prop = new Property(key, defaultValues, type);
            cat.put(key, prop);
        } else {
            return null;
        }
        prop.setDefaultValues(defaultValues);
        prop.setComment(comment);
        return prop;
    }

    private String normalize(String category) {
        return caseSensitiveCustomCategories ? category : category.toLowerCase(Locale.ENGLISH);
    }

    // ---- categories and keys

    public synchronized boolean hasCategory(String category) { return categories.get(category) != null; }

    public synchronized boolean hasKey(String category, String key) {
        ConfigCategory cat = categories.get(category);
        return cat != null && cat.containsKey(key);
    }

    /** Gets or creates the category; "a.b" creates "a" and its child "b". */
    public synchronized ConfigCategory getCategory(String category) {
        ConfigCategory ret = categories.get(category);
        if (ret != null) return ret;
        if (category.contains(CATEGORY_SPLITTER)) {
            String[] hierarchy = category.split(Pattern.quote(CATEGORY_SPLITTER));
            ConfigCategory parent = categories.get(hierarchy[0]);
            if (parent == null) {
                parent = new ConfigCategory(hierarchy[0]);
                categories.put(parent.getQualifiedName(), parent);
                changed = true;
            }
            ret = parent;
            for (int i = 1; i < hierarchy.length; i++) {
                String name = ConfigCategory.getQualifiedName(hierarchy[i], parent);
                ConfigCategory child = categories.get(name);
                if (child == null) {
                    child = new ConfigCategory(hierarchy[i], parent);
                    categories.put(name, child);
                    changed = true;
                }
                ret = child;
                parent = child;
            }
        } else {
            ret = new ConfigCategory(category);
            categories.put(category, ret);
            changed = true;
        }
        return ret;
    }

    public synchronized void removeCategory(ConfigCategory category) {
        for (ConfigCategory child : category.getChildren()) removeCategory(child);
        if (categories.containsKey(category.getQualifiedName())) {
            categories.remove(category.getQualifiedName());
            if (category.parent != null) category.parent.removeChild(category);
            changed = true;
        }
    }

    public synchronized Set<String> getCategoryNames() { return java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(categories.keySet())); }

    public synchronized Configuration setCategoryComment(String category, String comment) {
        getCategory(normalize(category)).setComment(comment);
        return this;
    }

    public void addCustomCategoryComment(String category, String comment) { setCategoryComment(category, comment); }

    public synchronized Configuration setCategoryLanguageKey(String category, String langKey) {
        getCategory(normalize(category)).setLanguageKey(langKey);
        return this;
    }

    public synchronized Configuration setCategoryConfigEntryClass(String category, Class clazz) {
        getCategory(normalize(category)).setConfigEntryClass(clazz);
        return this;
    }

    public synchronized Configuration setCategoryRequiresWorldRestart(String category, boolean requiresWorldRestart) {
        getCategory(normalize(category)).setRequiresWorldRestart(requiresWorldRestart);
        return this;
    }

    public synchronized Configuration setCategoryRequiresMcRestart(String category, boolean requiresMcRestart) {
        getCategory(normalize(category)).setRequiresMcRestart(requiresMcRestart);
        return this;
    }

    public synchronized Configuration setCategoryPropertyOrder(String category, List<String> propOrder) {
        getCategory(normalize(category)).setPropertyOrder(propOrder);
        return this;
    }

    /** Renames a key inside a category, keeping its value, comment and settings. */
    public synchronized boolean renameProperty(String category, String oldPropName, String newPropName) {
        if (hasCategory(category)) {
            ConfigCategory cat = getCategory(category);
            if (cat.containsKey(oldPropName) && !oldPropName.equalsIgnoreCase(newPropName)) {
                Property prop = cat.remove(oldPropName);
                prop.setName(newPropName);
                cat.put(newPropName, prop);
                return true;
            }
        }
        return false;
    }

    public synchronized boolean moveProperty(String oldCategory, String propName, String newCategory) {
        if (!oldCategory.equals(newCategory) && hasCategory(oldCategory) && getCategory(oldCategory).containsKey(propName)) {
            getCategory(newCategory).put(propName, getCategory(oldCategory).remove(propName));
            return true;
        }
        return false;
    }

    /** Copies the named categories (and their properties) from another config, replacing ours. */
    public synchronized void copyCategoryProps(Configuration fromConfig, String[] ctgys) {
        if (ctgys == null) ctgys = fromConfig.getCategoryNames().toArray(new String[0]);
        for (String ctgy : ctgys) {
            if (fromConfig.hasCategory(ctgy) && hasCategory(ctgy)) {
                ConfigCategory thiscat = getCategory(ctgy);
                ConfigCategory fromcat = fromConfig.getCategory(ctgy);
                for (Map.Entry<String, Property> entry : fromcat.getValues().entrySet())
                    if (thiscat.containsKey(entry.getKey())) thiscat.put(entry.getKey(), entry.getValue());
            }
        }
    }

    public File getConfigFile() { return file; }

    // ---- load / save

    public synchronized void load() {
        if (file == null) return;
        categories.clear();
        loadedConfigVersion = null;
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        if (!file.exists()) {
            try { if (!file.createNewFile()) return; } catch (IOException e) { LOG.error("Error creating config {}.", file, e); return; }
        }
        if (!file.canRead()) return;
        try (BufferedReader buffer = Files.newBufferedReader(file.toPath(), Charset.forName(defaultEncoding))) {
            parse(buffer);
        } catch (IOException e) {
            LOG.error("Error while loading config {}.", fileName, e);
        }
        resetChangedState();
    }

    /** Forge's character-by-character .cfg parser (comments are skipped, as Forge didn't load them). */
    private void parse(BufferedReader buffer) throws IOException {
        ConfigCategory currentCat = null;
        Property.Type type = null;
        List<String> tmpList = null;
        int lineNum = 0;
        String name = null;
        String line;
        while ((line = buffer.readLine()) != null) {
            lineNum++;
            int nameStart = -1, nameEnd = -1;
            boolean skip = false, quoted = false, isFirstNonWhitespaceCharOnLine = true;
            for (int i = 0; i < line.length() && !skip; ++i) {
                char c = line.charAt(i);
                if (Character.isLetterOrDigit(c) || ALLOWED_CHARS.indexOf(c) != -1 || (quoted && c != '"')) {
                    if (nameStart == -1) nameStart = i;
                    nameEnd = i;
                    isFirstNonWhitespaceCharOnLine = false;
                } else if (Character.isWhitespace(c)) {
                    // ignore space characters
                } else {
                    switch (c) {
                        case '#':
                            if (tmpList != null) break; // allow special characters as part of string lists
                            skip = true;
                            continue;
                        case '"':
                            if (tmpList != null) break;
                            if (quoted) quoted = false;
                            if (!quoted && nameStart == -1) quoted = true;
                            break;
                        case '{':
                            if (tmpList != null) break;
                            name = line.substring(nameStart, nameEnd + 1);
                            if (!caseSensitiveCustomCategories) name = name.toLowerCase(Locale.ENGLISH);
                            String qualifiedName = ConfigCategory.getQualifiedName(name, currentCat);
                            ConfigCategory cat = categories.get(qualifiedName);
                            if (cat == null) {
                                currentCat = new ConfigCategory(name, currentCat);
                                categories.put(qualifiedName, currentCat);
                            } else {
                                currentCat = cat;
                            }
                            name = null;
                            break;
                        case '}':
                            if (tmpList != null) break;
                            if (currentCat == null) throw new RuntimeException(String.format("Config file corrupt, attempted to close to many categories '%s:%d'", fileName, lineNum));
                            currentCat = currentCat.parent;
                            break;
                        case '=':
                            if (tmpList != null) break;
                            name = line.substring(nameStart, nameEnd + 1);
                            if (currentCat == null) throw new RuntimeException(String.format("'%s' has no scope in '%s:%d'", name, fileName, lineNum));
                            Property prop = new Property(name, line.substring(i + 1), type, true);
                            i = line.length();
                            currentCat.put(name, prop);
                            break;
                        case ':':
                            if (tmpList != null) break;
                            type = Property.Type.tryParse(line.substring(nameStart, nameEnd + 1).charAt(0));
                            nameStart = nameEnd = -1;
                            break;
                        case '<':
                            if ((tmpList != null && i + 1 == line.length()) || (tmpList == null && i + 1 != line.length())) {
                                throw new RuntimeException(String.format("Malformed list property \"%s:%d\"", fileName, lineNum));
                            } else if (i + 1 == line.length()) {
                                name = line.substring(nameStart, nameEnd + 1);
                                if (currentCat == null) throw new RuntimeException(String.format("'%s' has no scope in '%s:%d'", name, fileName, lineNum));
                                tmpList = new ArrayList<>();
                                skip = true;
                            }
                            break;
                        case '>':
                            if (tmpList == null) throw new RuntimeException(String.format("Malformed list property \"%s:%d\"", fileName, lineNum));
                            if (isFirstNonWhitespaceCharOnLine) {
                                currentCat.put(name, new Property(name, tmpList.toArray(new String[0]), type, true));
                                name = null;
                                tmpList = null;
                                type = null;
                            } // else allow special characters as part of string lists
                            break;
                        case '~':
                            if (tmpList != null) break;
                            if (line.trim().startsWith(CONFIG_VERSION_MARKER)) {
                                int colon = line.indexOf(':');
                                if (colon != -1) loadedConfigVersion = line.substring(colon + 1).trim();
                                skip = true;
                            }
                            break;
                        default:
                            if (tmpList != null) break;
                            throw new RuntimeException(String.format("Unknown character '%s' in '%s:%d'", c, fileName, lineNum));
                    }
                    isFirstNonWhitespaceCharOnLine = false;
                }
            }
            if (quoted) throw new RuntimeException(String.format("Unmatched quote in '%s:%d'", fileName, lineNum));
            else if (tmpList != null && !skip) tmpList.add(line.trim());
        }
        if (tmpList != null) throw new RuntimeException(String.format("Unclosed list property \"%s\" in '%s'", name, fileName));
    }

    public synchronized void save() {
        if (file == null) return;
        try {
            if (file.getParentFile() != null) file.getParentFile().mkdirs();
            if (!file.exists() && !file.createNewFile()) return;
            if (!file.canWrite()) return;
            try (BufferedWriter buffer = Files.newBufferedWriter(file.toPath(), Charset.forName(defaultEncoding))) {
                buffer.write("# Configuration file" + NEW_LINE + NEW_LINE);
                if (definedConfigVersion != null) buffer.write(CONFIG_VERSION_MARKER + ": " + definedConfigVersion + NEW_LINE + NEW_LINE);
                for (ConfigCategory cat : categories.values()) {
                    if (!cat.isChild()) {
                        cat.write(buffer, 0);
                        buffer.newLine();
                    }
                }
            }
            resetChangedState();
        } catch (IOException e) {
            LOG.error("Error while saving config {}.", fileName, e);
        }
    }

    public synchronized boolean hasChanged() {
        if (changed) return true;
        for (ConfigCategory cat : categories.values()) if (cat.hasChanged()) return true;
        return false;
    }

    private void resetChangedState() {
        changed = false;
        for (ConfigCategory cat : categories.values()) cat.resetChangedState();
    }

    // ---- convenience getters (add "[default: ...]" / "[range: ...]" to the comment, as Forge did)

    public String getString(String name, String category, String defaultValue, String comment) { return getString(name, category, defaultValue, comment, name, (Pattern) null); }
    public String getString(String name, String category, String defaultValue, String comment, String langKey) { return getString(name, category, defaultValue, comment, langKey, (Pattern) null); }
    public String getString(String name, String category, String defaultValue, String comment, Pattern pattern) { return getString(name, category, defaultValue, comment, name, pattern); }

    public String getString(String name, String category, String defaultValue, String comment, String langKey, Pattern pattern) {
        Property prop = get(category, name, defaultValue);
        prop.setLanguageKey(langKey);
        prop.setValidationPattern(pattern);
        prop.setComment(comment + " [default: " + defaultValue + "]");
        return prop.getString();
    }

    public String getString(String name, String category, String defaultValue, String comment, String[] validValues) { return getString(name, category, defaultValue, comment, validValues, name); }

    public String getString(String name, String category, String defaultValue, String comment, String[] validValues, String langKey) {
        Property prop = get(category, name, defaultValue);
        prop.setValidValues(validValues);
        prop.setLanguageKey(langKey);
        prop.setComment(comment + " [default: " + defaultValue + "]");
        return prop.getString();
    }

    public String[] getStringList(String name, String category, String[] defaultValues, String comment) { return getStringList(name, category, defaultValues, comment, null, name); }
    public String[] getStringList(String name, String category, String[] defaultValue, String comment, String[] validValues) { return getStringList(name, category, defaultValue, comment, validValues, name); }

    public String[] getStringList(String name, String category, String[] defaultValue, String comment, String[] validValues, String langKey) {
        Property prop = get(category, name, defaultValue);
        prop.setLanguageKey(langKey);
        prop.setValidValues(validValues);
        prop.setComment(comment + " [default: " + prop.getDefault() + "]");
        return prop.getStringList();
    }

    public boolean getBoolean(String name, String category, boolean defaultValue, String comment) { return getBoolean(name, category, defaultValue, comment, name); }

    public boolean getBoolean(String name, String category, boolean defaultValue, String comment, String langKey) {
        Property prop = get(category, name, defaultValue);
        prop.setLanguageKey(langKey);
        prop.setComment(comment + " [default: " + defaultValue + "]");
        return prop.getBoolean(defaultValue);
    }

    public int getInt(String name, String category, int defaultValue, int minValue, int maxValue, String comment) { return getInt(name, category, defaultValue, minValue, maxValue, comment, name); }

    public int getInt(String name, String category, int defaultValue, int minValue, int maxValue, String comment, String langKey) {
        Property prop = get(category, name, defaultValue);
        prop.setLanguageKey(langKey);
        prop.setComment(comment + " [range: " + minValue + " ~ " + maxValue + ", default: " + defaultValue + "]");
        prop.setMinValue(minValue);
        prop.setMaxValue(maxValue);
        int v = prop.getInt(defaultValue);
        return v < minValue ? minValue : (v > maxValue ? maxValue : v);
    }

    public float getFloat(String name, String category, float defaultValue, float minValue, float maxValue, String comment) { return getFloat(name, category, defaultValue, minValue, maxValue, comment, name); }

    /** As in Forge, a float is stored as an S: (string) entry. */
    public float getFloat(String name, String category, float defaultValue, float minValue, float maxValue, String comment, String langKey) {
        Property prop = get(category, name, Float.toString(defaultValue), name);
        prop.setLanguageKey(langKey);
        prop.setComment(comment + " [range: " + minValue + " ~ " + maxValue + ", default: " + defaultValue + "]");
        prop.setMinValue(minValue);
        prop.setMaxValue(maxValue);
        try {
            float f = Float.parseFloat(prop.getString());
            return Math.max(minValue, Math.min(maxValue, f));
        } catch (Exception e) {
            LOG.error("Failed to get float for {}/{}", name, category, e);
        }
        return defaultValue;
    }

    /** Forge's rule: names with characters outside [letters, digits, ._-] are written in double quotes. */
    static String quoteName(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isLetterOrDigit(c) && ALLOWED_CHARS.indexOf(c) < 0) return '"' + s + '"';
        }
        return s;
    }
}
