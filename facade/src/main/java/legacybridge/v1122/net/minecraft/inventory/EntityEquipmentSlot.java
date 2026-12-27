// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum EntityEquipmentSlot {
    MAINHAND(Type.HAND, 0, 0, "mainhand"), OFFHAND(Type.HAND, 1, 5, "offhand"),
    FEET(Type.ARMOR, 0, 1, "feet"), LEGS(Type.ARMOR, 1, 2, "legs"), CHEST(Type.ARMOR, 2, 3, "chest"), HEAD(Type.ARMOR, 3, 4, "head");

    private final Type field_188462_g;  // slotType
    private final int field_188463_h;   // index within its type
    private final int field_188464_i;   // slotIndex
    private final String field_188465_j; // name
    EntityEquipmentSlot(Type type, int index, int slotIndex, String name) {
        field_188462_g = type; field_188463_h = index; field_188464_i = slotIndex; field_188465_j = name;
    }
    public Type func_188453_a() { return field_188462_g; }
    public int func_188454_b() { return field_188463_h; }
    public int func_188452_c() { return field_188464_i; }
    public String func_188450_d() { return field_188465_j; }

    public enum Type {
        HAND, ARMOR;
    }
}
