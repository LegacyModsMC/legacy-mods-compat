package legacybridge.facade;

import legacybridge.v1122.net.minecraft.enchantment.Enchantment;
import legacybridge.v1122.net.minecraft.enchantment.EnchantmentHelper;
import legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute;
import legacybridge.v1122.net.minecraft.init.Enchantments;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EnchantmentTest {
    @Test
    void vanillaTableIdsNamesAndLevels() {
        assertEquals(35, Enchantment.func_185258_b(Enchantments.field_185308_t), "fortune's 1.12.2 id");
        assertEquals(3, Enchantments.field_185308_t.func_77325_b());
        assertEquals("enchantment.untouching", Enchantments.field_185306_r.func_77320_a());
        assertSame(Enchantments.field_185302_k, Enchantment.func_185262_c(16));
        assertEquals(30, Enchantment.field_185264_b.func_148742_b().size());
    }

    @Test
    void stackEnchantmentsRoundTrip() {
        ItemStack s = new ItemStack(new Item());
        assertFalse(s.func_77948_v());
        assertEquals(0, EnchantmentHelper.func_77506_a(Enchantments.field_185304_p, s));
        s.func_77966_a(Enchantments.field_185304_p, 3);
        s.func_77966_a(Enchantments.field_185302_k, 5);
        assertTrue(s.func_77948_v());
        assertEquals(3, EnchantmentHelper.func_77506_a(Enchantments.field_185304_p, s));
        assertEquals(3.0F, EnchantmentHelper.func_152377_a(s, EnumCreatureAttribute.UNDEFINED), 1e-6, "sharpness V: 1 + 4 * 0.5");
        Map<Enchantment, Integer> m = new LinkedHashMap<>(EnchantmentHelper.func_82781_a(s));
        assertEquals(Map.of(Enchantments.field_185304_p, 3, Enchantments.field_185302_k, 5), m);
        m.remove(Enchantments.field_185304_p);
        EnchantmentHelper.func_82782_a(m, s);
        assertEquals(0, EnchantmentHelper.func_77506_a(Enchantments.field_185304_p, s));
        EnchantmentHelper.func_82782_a(Map.of(), s);
        assertFalse(s.func_77948_v(), "an empty map removes the list");
    }

    @Test
    void randomEnchantmentsFitTheItemAndEachOther() {
        var rand = new java.util.Random(1);
        boolean several = false;
        for (int i = 0; i < 300; i++) {
            var s = EnchantmentHelper.func_77504_a(rand, new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151040_l), 1 + i % 40, false); // iron sword
            List<Enchantment> on = new java.util.ArrayList<>(EnchantmentHelper.func_82781_a(s).keySet());
            assertFalse(on.isEmpty());
            several |= on.size() > 1;
            for (var a : on) {
                assertTrue(a.canApplyAtEnchantingTable(s) && !a.func_185261_e(), a.func_77320_a());
                for (var b : on) assertTrue(a == b || a.func_191560_c(b), a.func_77320_a() + " with " + b.func_77320_a());
            }
        }
        assertTrue(several);
        assertFalse(EnchantmentHelper.func_77504_a(rand, new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151055_y), 30, false).func_77948_v(), "a stick");
    }
}
