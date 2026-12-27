package legacybridge.facade;

import legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemArmor;
import legacybridge.v1122.net.minecraftforge.common.util.EnumHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumHelperTest {
    enum ModEnum { A; final int x; ModEnum() { this(0); } ModEnum(int x) { this.x = x; } }

    @Test
    void addsArmorAndToolMaterials() {
        ItemArmor.ArmorMaterial m = EnumHelper.addArmorMaterial("IC2_BRONZE", "ic2:bronze", 15, new int[]{2, 6, 5, 2}, 9, null, 0.5F);
        assertEquals("IC2_BRONZE", m.name());
        assertEquals(5, m.ordinal());                                     // after the 5 vanilla materials
        assertEquals(16 * 15, m.func_78046_a(EntityEquipmentSlot.CHEST)); // durability = MAX_DAMAGE_ARRAY[chest] * factor
        assertEquals("ic2:bronze", m.func_179242_c());
        ItemArmor helmet = new ItemArmor(m, 0, EntityEquipmentSlot.HEAD);
        assertEquals(11 * 15, helmet.func_77612_l());
        assertEquals(2, helmet.field_77879_b);

        Item.ToolMaterial t = EnumHelper.addToolMaterial("IC2_TOOL", 2, 350, 6.0F, 2.0F, 13);
        assertEquals(350, t.func_77997_a());
        assertSame(t, t.setRepairItem(null));
        assertThrows(RuntimeException.class, () -> Item.ToolMaterial.IRON.setRepairItem(null));
    }

    @Test
    void addsToAnyEnumWithMatchingConstructor() {
        ModEnum b = (ModEnum) EnumHelper.addEnum(ModEnum.class, "B", new Class[]{int.class}, new Object[]{7});
        ModEnum c = (ModEnum) EnumHelper.addEnum(ModEnum.class, "C", new Class[0], new Object[0]);
        assertEquals(1, b.ordinal());
        assertEquals(2, c.ordinal());
        assertEquals(7, b.x);
        assertSame(ModEnum.class, b.getDeclaringClass());
        assertThrows(RuntimeException.class, () -> EnumHelper.addEnum(ModEnum.class, "D", new Class[]{String.class}, new Object[]{"no such constructor"}));
    }
}
