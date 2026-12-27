// Hand-written: Forge 1.12.2 ConfigManager. The public fields of a mod's @Config classes are its settings: read from config/<name>.cfg when the mod is
// constructed (LegacyLifecycle.setMod), written there with their Java defaults the first time.
package legacybridge.v1122.net.minecraftforge.common.config;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ConfigManager {
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("LegacyBridge");
    /** One per file: several classes may share a file (each has its own category) */
    private static final Map<java.io.File, Configuration> FILES = new HashMap<>();
    private static final java.util.Set<Class<?>> LOADED = new java.util.HashSet<>();

    public static void load(String modid, Config.Type type) { sync(modid, type); }

    /** First call for a class: the file's values go into its fields. Later calls: a field the mod changed goes to the file. */
    public static synchronized void sync(String modid, Config.Type type) {
        for (Class<?> c : legacybridge.facade.lifecycle.LegacyLifecycle.annotatedClasses("Lnet/minecraftforge/common/config/Config;")) {
            Config a = c.getAnnotation(Config.class);
            if (a == null || !a.modid().equals(modid) || a.type() != type) continue;
            try {
                java.io.File file = new java.io.File(legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().getConfigDir(), (a.name().isEmpty() ? modid : a.name()) + ".cfg");
                Configuration cfg = FILES.computeIfAbsent(file, Configuration::new);
                legacyBridgeSync(cfg, c, LOADED.add(c));
                if (cfg.hasChanged() || !file.exists()) cfg.save();
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOG.error("legacy mod {}: settings class {} not read, its defaults stay", modid, c.getName(), e);
            }
        }
    }

    public static void legacyBridgeSync(Configuration cfg, Class<?> c, boolean loading) throws ReflectiveOperationException {
        Config a = c.getAnnotation(Config.class);
        sync(cfg, c, null, a.category(), a.modid(), loading);
    }

    private static void sync(Configuration cfg, Class<?> c, Object owner, String category, String modid, boolean loading) throws ReflectiveOperationException {
        for (Field f : c.getDeclaredFields()) {
            int m = f.getModifiers();
            if (!Modifier.isPublic(m) || Modifier.isStatic(m) != (owner == null) || f.isSynthetic() || f.isAnnotationPresent(Config.Ignore.class)) continue;
            f.setAccessible(true); // the class around it may not be public
            Object value = f.get(owner);
            String name = f.isAnnotationPresent(Config.Name.class) ? f.getAnnotation(Config.Name.class).value() : f.getName();
            String sub = (category.isEmpty() ? "" : category + Configuration.CATEGORY_SPLITTER) + name.toLowerCase(Locale.ENGLISH);
            String comment = f.isAnnotationPresent(Config.Comment.class) ? String.join("\n", f.getAnnotation(Config.Comment.class).value()) : null;
            String langKey = f.isAnnotationPresent(Config.LangKey.class) ? f.getAnnotation(Config.LangKey.class).value() : modid + "." + sub;
            boolean mc = f.isAnnotationPresent(Config.RequiresMcRestart.class), world = f.isAnnotationPresent(Config.RequiresWorldRestart.class);
            Class<?> type = f.getType();
            if (kind(type.isArray() ? type.getComponentType() : type) != null) {
                if (Modifier.isFinal(m) || value == null) continue;
                Object now = property(cfg, category, name, type, value, comment, loading, f);
                cfg.getCategory(category).get(name).setLanguageKey(langKey).setRequiresMcRestart(mc).setRequiresWorldRestart(world);
                if (now != value) f.set(owner, now);
                continue;
            }
            if (value == null || !(value instanceof Map) && type.getSuperclass() != Object.class) continue;
            cfg.getCategory(sub);
            if (comment != null) cfg.setCategoryComment(sub, comment);
            cfg.setCategoryLanguageKey(sub, langKey).setCategoryRequiresMcRestart(sub, mc).setCategoryRequiresWorldRestart(sub, world);
            if (value instanceof Map<?, ?> map) map(cfg, sub, (Map<String, Object>) map, loading, f);
            else sync(cfg, type, value, sub, modid, loading);
        }
    }

    /** A map is a category of its own, one setting per key. shortcut: keys only the file has are ignored, upgrade when a mod lets players add their own. */
    private static void map(Configuration cfg, String category, Map<String, Object> map, boolean loading, Field f) {
        for (Map.Entry<String, Object> e : map.entrySet()) {
            Object v = e.getValue();
            if (v == null || kind(v.getClass().isArray() ? v.getClass().getComponentType() : v.getClass()) == null) continue;
            Object now = property(cfg, category, e.getKey(), v.getClass(), v, null, loading, f);
            if (now != v) e.setValue(now);
        }
    }

    /** One setting: the value the field should have now (the given object itself when it needn't change). */
    private static Object property(Configuration cfg, String category, String name, Class<?> type, Object value, String comment, boolean loading, Field f) {
        boolean list = type.isArray();
        Class<?> one = list ? type.getComponentType() : type;
        String[] texts = texts(value);
        Property p = loading ? null : cfg.getCategory(category).get(name);
        if (p == null) {
            StringBuilder text = new StringBuilder(comment == null ? "" : comment);
            Config.RangeInt ints = f.getAnnotation(Config.RangeInt.class);
            Config.RangeDouble doubles = f.getAnnotation(Config.RangeDouble.class);
            if (ints != null) text.append("\nMin: ").append(ints.min()).append("\nMax: ").append(ints.max());
            if (doubles != null) text.append("\nMin: ").append(doubles.min()).append("\nMax: ").append(doubles.max());
            if (one.isEnum()) text.append("\nValid values:\n").append(String.join("\n", texts(one.getEnumConstants())));
            p = list ? cfg.get(category, name, texts, text.toString().strip(), kind(one)) : cfg.get(category, name, texts[0], text.toString().strip(), kind(one));
            if (ints != null) p.setMinValue(ints.min()).setMaxValue(ints.max());
            if (doubles != null) p.setMinValue(doubles.min()).setMaxValue(doubles.max());
        }
        String[] inFile = list ? p.getStringList() : new String[] {p.getString()};
        if (java.util.Arrays.equals(inFile, texts)) return value;
        if (!loading && !p.hasChanged()) { // the mod changed the field
            if (list) p.setValues(texts); else p.setValue(texts[0]);
            return value;
        }
        try {
            if (!list) return parse(one, inFile[0]);
            Object out = Array.newInstance(one, inFile.length);
            for (int i = 0; i < inFile.length; i++) Array.set(out, i, parse(one, inFile[i]));
            return out;
        } catch (IllegalArgumentException e) { // NumberFormatException too
            LOG.warn("{}: setting {}.{} can't be {}, using {}", cfg, category, name, String.join(", ", inFile), String.join(", ", texts));
            return value;
        }
    }

    /** The kind of value a field type is stored as, null: not a single value. */
    private static Property.Type kind(Class<?> t) {
        if (t == boolean.class || t == Boolean.class) return Property.Type.BOOLEAN;
        if (t == int.class || t == Integer.class || t == byte.class || t == Byte.class || t == short.class || t == Short.class) return Property.Type.INTEGER;
        if (t == double.class || t == Double.class || t == float.class || t == Float.class) return Property.Type.DOUBLE;
        return t == String.class || t == char.class || t == Character.class || t.isEnum() ? Property.Type.STRING : null;
    }

    private static String[] texts(Object value) {
        if (!value.getClass().isArray()) return new String[] {text(value)};
        String[] out = new String[Array.getLength(value)];
        for (int i = 0; i < out.length; i++) out[i] = text(Array.get(value, i));
        return out;
    }

    private static String text(Object v) { return v instanceof Enum<?> e ? e.name() : String.valueOf(v); }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object parse(Class<?> t, String s) {
        if (t == String.class) return s;
        if (t.isEnum()) return Enum.valueOf((Class) t, s.trim());
        if (t == char.class || t == Character.class) { if (s.length() != 1) throw new IllegalArgumentException(s); return s.charAt(0); }
        s = s.trim();
        if (t == boolean.class || t == Boolean.class) {
            if (!s.equalsIgnoreCase("true") && !s.equalsIgnoreCase("false")) throw new IllegalArgumentException(s);
            return Boolean.valueOf(s);
        }
        if (t == byte.class || t == Byte.class) return Byte.valueOf(s);
        if (t == short.class || t == Short.class) return Short.valueOf(s);
        if (t == int.class || t == Integer.class) return Integer.valueOf(s);
        return t == float.class || t == Float.class ? (Object) Float.valueOf(s) : (Object) Double.valueOf(s);
    }
}
