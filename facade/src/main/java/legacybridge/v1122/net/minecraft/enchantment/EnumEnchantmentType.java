package legacybridge.v1122.net.minecraft.enchantment;

import legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot;
import legacybridge.v1122.net.minecraft.item.ItemArmor;

public enum EnumEnchantmentType {
    ALL, ARMOR, ARMOR_FEET, ARMOR_LEGS, ARMOR_CHEST, ARMOR_HEAD, WEAPON, DIGGER, FISHING_ROD, BREAKABLE, BOW, WEARABLE;
    /** canEnchantItem */
    public boolean func_77557_a(legacybridge.v1122.net.minecraft.item.Item item) {
        return switch (this) {
            case ALL -> java.util.Arrays.stream(values()).anyMatch(t -> t != ALL && t.func_77557_a(item));
            case ARMOR -> item instanceof ItemArmor;
            case ARMOR_FEET -> armor(item, EntityEquipmentSlot.FEET);
            case ARMOR_LEGS -> armor(item, EntityEquipmentSlot.LEGS);
            case ARMOR_CHEST -> armor(item, EntityEquipmentSlot.CHEST);
            case ARMOR_HEAD -> armor(item, EntityEquipmentSlot.HEAD);
            case WEAPON -> item instanceof legacybridge.v1122.net.minecraft.item.ItemSword;
            case DIGGER -> item instanceof legacybridge.v1122.net.minecraft.item.ItemTool;
            case FISHING_ROD -> item instanceof legacybridge.v1122.net.minecraft.item.ItemFishingRod;
            case BREAKABLE -> item.func_77645_m();
            case BOW -> item instanceof legacybridge.v1122.net.minecraft.item.ItemBow;
            case WEARABLE -> item instanceof ItemArmor; // shortcut: 1.12.2 also took the elytra, pumpkins and heads (only for the two curses)
        };
    }
    private static boolean armor(legacybridge.v1122.net.minecraft.item.Item item, EntityEquipmentSlot slot) { return item instanceof ItemArmor a && a.field_77881_a == slot; }
}
