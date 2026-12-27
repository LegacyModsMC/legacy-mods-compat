package legacybridge.v1122.net.minecraft.client.resources;

/** 1.12.2's loaded translations (D20): key=value lines from every domain's lang/<language>.lang. IC2 adds its own strings to the map by reflection. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Locale {
    java.util.Map<String, String> field_135032_a = new java.util.HashMap<>(); // properties
    private boolean field_135029_b; // unicode

    public Locale() {}

    /** loadLocaleDataFiles: each language's file from every domain, later files winning. */
    public synchronized void func_135022_a(IResourceManager rm, java.util.List<String> languages) {
        field_135032_a.clear();
        java.util.Set<String> domains = rm instanceof SimpleReloadableResourceManager s ? s.func_135055_a() : java.util.Set.of("minecraft");
        for (String lang : languages)
            for (String domain : domains) {
                try {
                    for (Object o : rm.func_135056_b(new legacybridge.v1122.net.minecraft.util.ResourceLocation(domain, "lang/" + lang + ".lang"))) {
                        try (IResource r = (IResource) o) { load(r.func_110527_b()); }
                    }
                } catch (java.io.IOException ignored) {} // no lang file in this domain
            }
    }

    void load(java.io.InputStream in) throws java.io.IOException {
        for (String line : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\r?\n")) {
            int eq = line.indexOf('=');
            if (line.isEmpty() || line.charAt(0) == '#' || eq <= 0) continue;
            field_135032_a.put(line.substring(0, eq), line.substring(eq + 1));
        }
    }

    /** formatMessage */
    public String func_135023_a(String key, Object[] args) {
        String s = field_135032_a.get(key);
        if (s == null) s = legacybridge.v1122.net.minecraft.util.text.translation.LanguageMap.func_74808_a().func_74805_b(key); // the mods' own files first, then vanilla's keys (container.inventory), else the key itself
        try { return String.format(s, args); } catch (java.util.IllegalFormatException e) { return "Format error: " + s; }
    }

    /** hasKey */
    public boolean func_188568_a(String key) { return field_135032_a.containsKey(key); }
}
