// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraft.util.text.translation;

/**
 * 1.12.2's server-side translation table (en_us). Legacy mods fill it with their own strings.
 *
 * <p>SHAPE MATTERS: IC2 (ic2.core.init.Localization.getLanguageMapMap) finds this map by reflection,
 * taking the first declared method returning LanguageMap (called with no arguments) and then the
 * field of type Map. Keep exactly one of each, as in 1.12.2. Covered by LanguageMapTest.
 *
 * <p>Vanilla keys the mods don't define come from the modern game's own strings (Backend.translate);
 * most 1.12.2 keys still exist (container.inventory). Others come back as the key itself.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LanguageMap {
    private static final LanguageMap instance = new LanguageMap();
    private final java.util.Map<String, String> languageList = new java.util.concurrent.ConcurrentHashMap<>();

    /** Apart from the table above: IC2 takes the first Map field here. */
    private static final class Renamed {
        static final java.util.Map<String, String> CREATURES = java.util.Map.of("villager_golem", "iron_golem", "snow_man", "snow_golem", "pig_zombie", "zombified_piglin",
                "lava_slime", "magma_cube", "ozelot", "ocelot", "entity_horse", "horse", "mushroom_cow", "mooshroom", "wither_boss", "wither", "evocation_illager", "evoker", "vindication_illager", "vindicator");
    }

    public LanguageMap() {}

    /** getInstance */
    public static LanguageMap func_74808_a() { return instance; }

    /** translateKey: the key itself when unknown, as 1.12.2. */
    public synchronized String func_74805_b(String key) {
        String s = languageList.get(key);
        if (s == null) s = vanilla(key);
        return s == null ? key : s;
    }

    private static String vanilla(String key) {
        try {
            var b = legacybridge.facade.backend.Backend.Holder.get();
            String s = b.translate(key);
            String m = s == null ? modernKey(key) : null;
            return m == null ? s : b.translate(m);
        } catch (IllegalStateException e) { return null; }
    }

    /** 1.12 vanilla key -> modern one: tile.enderChest.name -> block.minecraft.ender_chest; null if not of that shape.
     *  shortcut: camelCase -> snake_case only; renamed blocks (e.g. tile.stonebrick) stay raw, add a table if a mod shows one. */
    public static String modernKey(String key) {
        var m = java.util.regex.Pattern.compile("(tile|item)\\.([A-Za-z]+)\\.name").matcher(key);
        if (key.startsWith("entity.") && key.endsWith(".name") && key.length() > 12) { // entity.MushroomCow.name -> entity.minecraft.mooshroom
            String old = snake(key.substring(7, key.length() - 5));
            return "entity.minecraft." + Renamed.CREATURES.getOrDefault(old, old);
        }
        if (key.startsWith("item.fireworksCharge.")) return "item.minecraft.firework_star." + (key.endsWith(".silver") ? "light_gray" : snake(key.substring(21))); // colour names (CodeChickenLib)
        if (key.startsWith("tile.bed.") && !key.equals("tile.bed.name")) return "block.minecraft.bed." + snake(key.substring(9));
        if (!m.matches()) return null;
        String snake = snake(m.group(2)).replaceFirst("^ingot_(.+)", "$1_ingot");
        return (m.group(1).equals("tile") ? "block" : "item") + ".minecraft." + snake;
    }

    private static String snake(String camel) { return camel.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT); }

    /** translateKeyFormat */
    public synchronized String func_74803_a(String key, Object... args) {
        String s = func_74805_b(key);
        try {
            return String.format(s, args);
        } catch (java.util.IllegalFormatException e) {
            return "Format error: " + s;
        }
    }

    /** isKeyTranslated */
    public synchronized boolean func_94520_b(String key) { return languageList.containsKey(key) || vanilla(key) != null; }
    // ---- added by tools/stubgen --merge
    public static void inject(java.io.InputStream p0) {
        legacybridge.facade.Stub.hit("LanguageMap.inject(Ljava/io/InputStream;)V");
    }
}
