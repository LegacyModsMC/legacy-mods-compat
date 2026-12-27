package legacybridge.v1122.net.minecraft.world;

/**
 * 1.12.2's dimension type. An enum there, which Forge's {@code register} grew at run time; here a class with the three vanilla
 * constants and the enum methods legacy bytecode may call, so mods can add types (D22).
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public final class DimensionType {
    private static final java.util.List<DimensionType> ALL = new java.util.concurrent.CopyOnWriteArrayList<>();
    public static final DimensionType OVERWORLD = new DimensionType("OVERWORLD", 0, "overworld", "", null, true);
    public static final DimensionType NETHER = new DimensionType("NETHER", -1, "the_nether", "_nether", null, false);
    public static final DimensionType THE_END = new DimensionType("THE_END", 1, "the_end", "_end", null, false);

    private final String constant;
    private final int id;
    private final String name;
    private final String suffix;
    private final Class providerClass;
    private final boolean keepLoaded;
    private final int ordinal;

    private DimensionType(String constant, int id, String name, String suffix, Class providerClass, boolean keepLoaded) {
        this.constant = constant; this.id = id; this.name = name; this.suffix = suffix; this.providerClass = providerClass; this.keepLoaded = keepLoaded;
        this.ordinal = ALL.size();
        ALL.add(this);
    }

    /** getId: the 1.12.2 dimension id. */
    public int func_186068_a() { return id; }
    /** getName */
    public java.lang.String func_186065_b() { return name; }
    /** getSuffix */
    public java.lang.String func_186067_c() { return suffix; }
    /** The mod's WorldProvider class; null for the vanilla three (the bridge's own provider serves them). */
    public Class legacyBridgeProviderClass() { return providerClass; }
    public boolean shouldLoadSpawn() { return keepLoaded; }

    /** Forge's DimensionType.register(name, suffix, id, provider, keepLoaded). */
    public static DimensionType register(java.lang.String name, java.lang.String suffix, int id, java.lang.Class provider, boolean keepLoaded) {
        for (DimensionType t : ALL) if (t.id == id && t.providerClass == provider && t.name.equals(name)) return t; // a mod initialised twice
        return new DimensionType(name.toUpperCase(java.util.Locale.ROOT), id, name, suffix, provider, keepLoaded);
    }

    /** getById: as 1.12.2, an unknown id is an error. */
    public static DimensionType func_186069_a(int id) {
        for (DimensionType t : ALL) if (t.id == id) return t;
        throw new IllegalArgumentException("Invalid dimension id " + id);
    }
    /** byName */
    public static DimensionType func_193417_a(String name) {
        for (DimensionType t : ALL) if (t.name.equals(name)) return t;
        throw new IllegalArgumentException("Invalid dimension " + name);
    }

    // the java.lang.Enum surface legacy bytecode may use (switches, values(), name())
    public static DimensionType[] values() { return ALL.toArray(new DimensionType[0]); }
    public static DimensionType valueOf(String constant) {
        for (DimensionType t : ALL) if (t.constant.equals(constant)) return t;
        throw new IllegalArgumentException("No enum constant DimensionType." + constant);
    }
    public int ordinal() { return ordinal; }
    public String name() { return constant; }
    @Override public String toString() { return constant; }
}
