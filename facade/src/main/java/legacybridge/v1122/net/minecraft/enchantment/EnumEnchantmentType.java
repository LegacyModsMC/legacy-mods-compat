// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.enchantment;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum EnumEnchantmentType {
    ALL, ARMOR, ARMOR_FEET, ARMOR_LEGS, ARMOR_CHEST, ARMOR_HEAD, WEAPON, DIGGER, FISHING_ROD, BREAKABLE, BOW, WEARABLE;
    /** canEnchantItem */
    public boolean func_77557_a(legacybridge.v1122.net.minecraft.item.Item item) {
        return switch (this) {
            case ALL -> java.util.Arrays.stream(values()).anyMatch(t -> t != ALL && t.func_77557_a(item));
            case ARMOR -> item instanceof legacybridge.v1122.net.minecraft.item.ItemArmor;
            case ARMOR_FEET -> armor(item, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.FEET);
            case ARMOR_LEGS -> armor(item, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.LEGS);
            case ARMOR_CHEST -> armor(item, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.CHEST);
            case ARMOR_HEAD -> armor(item, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.HEAD);
            case WEAPON -> item instanceof legacybridge.v1122.net.minecraft.item.ItemSword;
            case DIGGER -> item instanceof legacybridge.v1122.net.minecraft.item.ItemTool;
            case FISHING_ROD -> item instanceof legacybridge.v1122.net.minecraft.item.ItemFishingRod;
            case BREAKABLE -> item.func_77645_m();
            case BOW -> item instanceof legacybridge.v1122.net.minecraft.item.ItemBow;
            case WEARABLE -> item instanceof legacybridge.v1122.net.minecraft.item.ItemArmor; // shortcut: 1.12.2 also took the elytra, pumpkins and heads (only for the two curses)
        };
    }
    private static boolean armor(legacybridge.v1122.net.minecraft.item.Item item, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) { return item instanceof legacybridge.v1122.net.minecraft.item.ItemArmor a && a.field_77881_a == slot; }
}
