package legacybridge.v1122.net.minecraft.item;

public class ItemHangingEntity extends Item {
    private Class field_82811_a; // hangingEntityClass
    public ItemHangingEntity(Class entity) { field_82811_a = entity; } // shortcut: not put on the decorations tab (Tinkers picks its own)
    protected ItemHangingEntity() {}
}
