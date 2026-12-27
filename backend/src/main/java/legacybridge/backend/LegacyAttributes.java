package legacybridge.backend;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

import java.util.Map;

/**
 * A legacy item's attribute modifiers (1.12.2 Item.getAttributeModifiers per slot and stack: IC2's nano saber and
 * chainsaw, every ItemTool's damage and speed) as the modern stack's, computed whenever the game asks. 1.12.2's two
 * weapon ids become the modern base attack ids, so tooltips read as a weapon's. Armour keeps its own static armour points.
 */
final class LegacyAttributes {
    private LegacyAttributes() {}

    private static final java.util.UUID ATTACK_DAMAGE = java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    private static final java.util.UUID ATTACK_SPEED = java.util.UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");

    /** 1.12.2's attribute names and the modern attributes they are. */
    static final Map<String, Holder<Attribute>> BY_NAME = Map.of(
            "generic.attackDamage", Attributes.ATTACK_DAMAGE, "generic.attackSpeed", Attributes.ATTACK_SPEED,
            "generic.movementSpeed", Attributes.MOVEMENT_SPEED, "generic.maxHealth", Attributes.MAX_HEALTH,
            "generic.knockbackResistance", Attributes.KNOCKBACK_RESISTANCE, "generic.armor", Attributes.ARMOR,
            "generic.armorToughness", Attributes.ARMOR_TOUGHNESS, "generic.luck", Attributes.LUCK,
            "generic.followRange", Attributes.FOLLOW_RANGE);

    static void onModifiers(ItemAttributeModifierEvent e) {
        var stack = e.getItemStack();
        if (!(stack.getItem() instanceof LegacyBridgeItem bi)) return;
        boolean armor = bi.legacy() instanceof legacybridge.v1122.net.minecraft.item.ItemArmor; // its armour points are already the item's own; its other modifiers are added (ProjectE's gem boots: speed)
        legacybridge.v1122.net.minecraft.item.ItemStack legacy;
        try { legacy = LegacyStacks.toLegacy(stack); } catch (RuntimeException ex) { return; }
        if (legacy == null || legacy.func_190926_b()) return;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HAND && slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            com.google.common.collect.Multimap<?, ?> mods;
            try {
                mods = bi.legacy().getAttributeModifiers(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.valueOf(slot.name()), legacy);
            } catch (RuntimeException | LinkageError ex) { continue; }
            if (mods == null) continue;
            for (var entry : mods.entries()) {
                var attr = BY_NAME.get(String.valueOf(entry.getKey()));
                if (attr == null || !(entry.getValue() instanceof legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier m)) continue;
                if (armor && (attr == Attributes.ARMOR || attr == Attributes.ARMOR_TOUGHNESS)) continue;
                e.addModifier(attr, new AttributeModifier(id(m.func_111167_a()), m.func_111164_d(), operation(m.func_111169_c())), EquipmentSlotGroup.bySlot(slot));
            }
        }
    }

    static Identifier id(java.util.UUID uuid) {
        if (ATTACK_DAMAGE.equals(uuid)) return Item.BASE_ATTACK_DAMAGE_ID;
        if (ATTACK_SPEED.equals(uuid)) return Item.BASE_ATTACK_SPEED_ID;
        return Identifier.fromNamespaceAndPath("legacybridge", "modifier/" + uuid.toString().toLowerCase(java.util.Locale.ROOT));
    }

    static AttributeModifier.Operation operation(int op) {
        return switch (op) {
            case 1 -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case 2 -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
            default -> AttributeModifier.Operation.ADD_VALUE;
        };
    }
}
