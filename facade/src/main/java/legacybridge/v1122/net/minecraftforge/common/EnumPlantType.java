package legacybridge.v1122.net.minecraftforge.common;

public enum EnumPlantType {
    Plains, Desert, Beach, Cave, Water, Nether, Crop;
    /** Forge's: the type of that name, made if new (mods' own plant types) */
    public static synchronized EnumPlantType getPlantType(String name) {
        for (EnumPlantType t : values()) if (t.name().equalsIgnoreCase(name)) return t;
        return Added.BY_NAME.computeIfAbsent(name, n -> (EnumPlantType) legacybridge.v1122.net.minecraftforge.common.util.EnumHelper.addEnum(EnumPlantType.class, n, new Class[0], new Object[0]));
    }
    /** shortcut: added types aren't in values() (this facade enum's array is final); keyed here so each name is made once. */
    private static final class Added { static final java.util.Map<String, EnumPlantType> BY_NAME = new java.util.HashMap<>(); }
}
