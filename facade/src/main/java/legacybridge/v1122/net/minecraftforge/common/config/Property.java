// Started as a GENERATED STUB (tools/stubgen); hand-implemented as a port of Forge 1.12.2 (14.23.5.2847).
package legacybridge.v1122.net.minecraftforge.common.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * One entry of a 1.12.2 Forge .cfg file: a single value or a list, kept as text as Forge did.
 * Same behaviour as Forge's: every set marks the property changed, getters fall back to the default.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Property {
    /** The type letter Forge wrote in front of each key is the first letter of the name (B:, I:, S:, D:, C:, M:). */
    public enum Type {
        STRING, INTEGER, BOOLEAN, DOUBLE, COLOR, MOD_ID;

        public static Type tryParse(char id) {
            for (Type t : values()) if (t.getID() == id) return t;
            return STRING;
        }

        public char getID() { return name().charAt(0); }
    }

    private String name;
    private String value;
    private String defaultValue;
    private String comment;
    private String[] values;
    private String[] defaultValues;
    private String[] validValues;
    private String[] validValuesDisplay;
    private String langKey;
    private String minValue;
    private String maxValue;
    private Class configEntryClass = null;
    private Class arrayEntryClass = null;
    private boolean requiresWorldRestart = false;
    private boolean showInGui = true;
    private boolean requiresMcRestart = false;
    private Pattern validationPattern;
    private final boolean wasRead;
    private final boolean isList;
    private boolean isListLengthFixed = false;
    private int maxListLength = -1;
    private final Type type;
    private boolean changed = false;

    public Property(String name, String value, Type type) { this(name, value, type, false, new String[0], name); }
    public Property(String name, String value, Type type, boolean read) { this(name, value, type, read, new String[0], name); }
    public Property(String name, String value, Type type, String[] validValues) { this(name, value, type, false, validValues, name); }
    public Property(String name, String value, Type type, String langKey) { this(name, value, type, false, new String[0], langKey); }
    public Property(String name, String value, Type type, boolean read, String langKey) { this(name, value, type, read, new String[0], langKey); }
    public Property(String name, String value, Type type, String[] validValues, String langKey) { this(name, value, type, false, validValues, langKey); }

    public Property(String name, String value, Type type, boolean read, String[] validValues, String langKey) {
        setName(name);
        this.value = value;
        this.values = new String[0];
        this.type = type;
        this.wasRead = read;
        this.isList = false;
        this.defaultValue = value;
        this.defaultValues = new String[0];
        this.validValues = validValues;
        this.langKey = langKey;
        setDefaultBounds();
        this.comment = "";
    }

    public Property(String name, String[] values, Type type) { this(name, values, type, false); }
    public Property(String name, String[] values, Type type, boolean read) { this(name, values, type, read, new String[0], name); }
    public Property(String name, String[] values, Type type, String langKey) { this(name, values, type, false, new String[0], langKey); }
    public Property(String name, String[] values, Type type, boolean read, String langKey) { this(name, values, type, read, new String[0], langKey); }
    public Property(String name, String[] values, Type type, String[] validValues) { this(name, values, type, false, validValues, name); }
    public Property(String name, String[] values, Type type, String[] validValues, String langKey) { this(name, values, type, false, validValues, langKey); }

    public Property(String name, String[] values, Type type, boolean read, String[] validValues, String langKey) {
        setName(name);
        this.type = type;
        this.values = Arrays.copyOf(values, values.length);
        this.wasRead = read;
        this.isList = true;
        this.value = "";
        this.defaultValue = joinDefaults(values);
        this.defaultValues = Arrays.copyOf(values, values.length);
        this.validValues = validValues;
        this.langKey = langKey;
        setDefaultBounds();
        this.comment = "";
    }

    private void setDefaultBounds() {
        if (type == Type.DOUBLE) { minValue = String.valueOf(-Double.MAX_VALUE); maxValue = String.valueOf(Double.MAX_VALUE); }
        else { minValue = String.valueOf(Integer.MIN_VALUE); maxValue = String.valueOf(Integer.MAX_VALUE); }
    }

    /** Forge's display form of a list default: "[a], [b]". */
    private static String joinDefaults(String[] values) {
        StringBuilder sb = new StringBuilder();
        for (String s : values) sb.append(sb.length() == 0 ? "" : ", ").append('[').append(s).append(']');
        return sb.toString();
    }

    // ---- defaults

    public boolean isDefault() {
        if (isBooleanList()) {
            if (values.length != defaultValues.length) return false;
            for (int i = 0; i < values.length; i++) if (Boolean.parseBoolean(values[i]) != Boolean.parseBoolean(defaultValues[i])) return false;
            return true;
        }
        if (isIntList()) {
            if (values.length != defaultValues.length) return false;
            try {
                for (int i = 0; i < values.length; i++) if (Integer.parseInt(values[i]) != Integer.parseInt(defaultValues[i])) return false;
            } catch (NumberFormatException e) { return false; }
            return true;
        }
        if (isDoubleList()) {
            if (values.length != defaultValues.length) return false;
            try {
                for (int i = 0; i < values.length; i++) if (Double.parseDouble(values[i]) != Double.parseDouble(defaultValues[i])) return false;
            } catch (NumberFormatException e) { return false; }
            return true;
        }
        if (isList()) return Arrays.equals(values, defaultValues);
        if (type == Type.BOOLEAN && isBooleanValue()) return Boolean.parseBoolean(value) == Boolean.parseBoolean(defaultValue);
        try {
            if (type == Type.INTEGER && isIntValue()) return Integer.parseInt(value) == Integer.parseInt(defaultValue);
            if (type == Type.DOUBLE && isDoubleValue()) return Double.parseDouble(value) == Double.parseDouble(defaultValue);
        } catch (NumberFormatException e) { return false; }
        return value.equals(defaultValue);
    }

    public Property setToDefault() {
        this.value = this.defaultValue;
        this.values = Arrays.copyOf(this.defaultValues, this.defaultValues.length);
        return this;
    }

    public String getDefault() { return defaultValue; }
    public String[] getDefaults() { return Arrays.copyOf(defaultValues, defaultValues.length); }

    public Property setDefaultValue(String defaultValue) { this.defaultValue = defaultValue; return this; }
    public Property setDefaultValue(int defaultValue) { return setDefaultValue(Integer.toString(defaultValue)); }
    public Property setDefaultValue(boolean defaultValue) { return setDefaultValue(Boolean.toString(defaultValue)); }
    public Property setDefaultValue(double defaultValue) { return setDefaultValue(Double.toString(defaultValue)); }

    public Property setDefaultValues(String[] defaultValues) {
        this.defaultValue = joinDefaults(defaultValues);
        this.defaultValues = Arrays.copyOf(defaultValues, defaultValues.length);
        return this;
    }
    public Property setDefaultValues(int[] defaultValues) { return setDefaultValues(Arrays.stream(defaultValues).mapToObj(Integer::toString).toArray(String[]::new)); }
    public Property setDefaultValues(double[] defaultValues) { return setDefaultValues(Arrays.stream(defaultValues).mapToObj(Double::toString).toArray(String[]::new)); }
    public Property setDefaultValues(boolean[] defaultValues) { return setDefaultValues(toStrings(defaultValues)); }

    private static String[] toStrings(boolean[] b) {
        String[] s = new String[b.length];
        for (int i = 0; i < b.length; i++) s[i] = Boolean.toString(b[i]);
        return s;
    }

    // ---- metadata

    public Property setRequiresWorldRestart(boolean requiresWorldRestart) { this.requiresWorldRestart = requiresWorldRestart; return this; }
    public boolean requiresWorldRestart() { return requiresWorldRestart; }
    public Property setShowInGui(boolean showInGui) { this.showInGui = showInGui; return this; }
    public boolean showInGui() { return showInGui; }
    public Property setRequiresMcRestart(boolean requiresMcRestart) { this.requiresMcRestart = requiresMcRestart; return this; }
    public boolean requiresMcRestart() { return requiresMcRestart; }
    public Property setMaxListLength(int max) { this.maxListLength = max; return this; }
    public int getMaxListLength() { return maxListLength; }
    public Property setIsListLengthFixed(boolean isListLengthFixed) { this.isListLengthFixed = isListLengthFixed; return this; }
    public boolean isListLengthFixed() { return isListLengthFixed; }
    public Property setConfigEntryClass(Class clazz) { this.configEntryClass = clazz; return this; }
    public Class getConfigEntryClass() { return configEntryClass; }
    public Property setArrayEntryClass(Class clazz) { this.arrayEntryClass = clazz; return this; }
    public Class getArrayEntryClass() { return arrayEntryClass; }
    public Property setValidationPattern(Pattern validationPattern) { this.validationPattern = validationPattern; return this; }
    public Pattern getValidationPattern() { return validationPattern; }
    public Property setLanguageKey(String langKey) { this.langKey = langKey; return this; }
    public String getLanguageKey() { return langKey; }
    public Property setMinValue(int minValue) { this.minValue = Integer.toString(minValue); return this; }
    public Property setMaxValue(int maxValue) { this.maxValue = Integer.toString(maxValue); return this; }
    public Property setMinValue(double minValue) { this.minValue = Double.toString(minValue); return this; }
    public Property setMaxValue(double maxValue) { this.maxValue = Double.toString(maxValue); return this; }
    public String getMinValue() { return minValue; }
    public String getMaxValue() { return maxValue; }
    public Property setValidValues(String[] validValues) { this.validValues = validValues; return this; }
    public String[] getValidValues() { return validValues; }
    public Property setValidValuesDisplay(String[] validValuesDisplay) { this.validValuesDisplay = validValuesDisplay; return this; }
    public String[] getValidValuesDisplay() { return validValuesDisplay; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    /** True if this property was read from the file rather than created by a mod's get. */
    public boolean wasRead() { return wasRead; }
    public Type getType() { return type; }
    public boolean isList() { return isList; }
    public boolean hasChanged() { return changed; }
    void resetChangedState() { changed = false; }

    // ---- single values

    public String getString() { return value; }

    public int getInt() {
        try { return Integer.parseInt(value); } catch (NumberFormatException e) { return Integer.parseInt(defaultValue); }
    }
    public int getInt(int _default) {
        try { return Integer.parseInt(value); } catch (NumberFormatException e) { return _default; }
    }
    public boolean isIntValue() {
        try { Integer.parseInt(value); return true; } catch (NumberFormatException e) { return false; }
    }

    public long getLong() {
        try { return Long.parseLong(value); } catch (NumberFormatException e) { return Long.parseLong(defaultValue); }
    }
    public long getLong(long _default) {
        try { return Long.parseLong(value); } catch (NumberFormatException e) { return _default; }
    }
    public boolean isLongValue() {
        try { Long.parseLong(value); return true; } catch (NumberFormatException e) { return false; }
    }

    public boolean getBoolean(boolean _default) { return isBooleanValue() ? Boolean.parseBoolean(value) : _default; }
    public boolean getBoolean() { return isBooleanValue() ? Boolean.parseBoolean(value) : Boolean.parseBoolean(defaultValue); }
    public boolean isBooleanValue() {
        String v = value.toLowerCase(Locale.ENGLISH);
        return "true".equals(v) || "false".equals(v);
    }

    public double getDouble(double _default) {
        try { return Double.parseDouble(value); } catch (NumberFormatException e) { return _default; }
    }
    public double getDouble() {
        try { return Double.parseDouble(value); } catch (NumberFormatException e) { return Double.parseDouble(defaultValue); }
    }
    public boolean isDoubleValue() {
        try { Double.parseDouble(value); return true; } catch (NumberFormatException e) { return false; }
    }

    // ---- lists (bad entries are skipped, as in Forge)

    public String[] getStringList() { return values; }

    public int[] getIntList() {
        List<Integer> nums = new ArrayList<>();
        for (String v : values) try { nums.add(Integer.parseInt(v)); } catch (NumberFormatException e) { }
        return nums.stream().mapToInt(Integer::intValue).toArray();
    }
    public boolean isIntList() {
        if (!isList || type != Type.INTEGER) return false;
        for (String v : values) try { Integer.parseInt(v); } catch (NumberFormatException e) { return false; }
        return true;
    }

    public boolean[] getBooleanList() {
        List<Boolean> tmp = new ArrayList<>();
        for (String v : values) tmp.add(Boolean.parseBoolean(v));
        boolean[] out = new boolean[tmp.size()];
        for (int i = 0; i < out.length; i++) out[i] = tmp.get(i);
        return out;
    }
    public boolean isBooleanList() {
        if (!isList || type != Type.BOOLEAN) return false;
        for (String v : values) if (!"true".equalsIgnoreCase(v) && !"false".equalsIgnoreCase(v)) return false;
        return true;
    }

    public double[] getDoubleList() {
        List<Double> nums = new ArrayList<>();
        for (String v : values) try { nums.add(Double.parseDouble(v)); } catch (NumberFormatException e) { }
        return nums.stream().mapToDouble(Double::doubleValue).toArray();
    }
    public boolean isDoubleList() {
        if (!isList || type != Type.DOUBLE) return false;
        for (String v : values) try { Double.parseDouble(v); } catch (NumberFormatException e) { return false; }
        return true;
    }

    // ---- setters (each marks the property changed, as Forge's did)

    public Property setValue(String value) { this.value = value; changed = true; return this; }
    public void set(String value) { setValue(value); }
    public Property setValues(String[] values) { this.values = Arrays.copyOf(values, values.length); changed = true; return this; }
    public void set(String[] values) { setValues(values); }

    public Property setValue(int value) { return setValue(Integer.toString(value)); }
    public Property setValue(boolean value) { return setValue(Boolean.toString(value)); }
    public Property setValue(double value) { return setValue(Double.toString(value)); }
    public Property setValue(long value) { return setValue(Long.toString(value)); }
    public void set(int value) { setValue(value); }
    public void set(boolean value) { setValue(value); }
    public void set(double value) { setValue(value); }
    public void set(long value) { setValue(value); }

    public Property setValues(boolean[] values) { return setValues(toStrings(values)); }
    public Property setValues(int[] values) { return setValues(Arrays.stream(values).mapToObj(Integer::toString).toArray(String[]::new)); }
    public Property setValues(double[] values) { return setValues(Arrays.stream(values).mapToObj(Double::toString).toArray(String[]::new)); }
    public void set(boolean[] values) { setValues(values); }
    public void set(int[] values) { setValues(values); }
    public void set(double[] values) { setValues(values); }
}
