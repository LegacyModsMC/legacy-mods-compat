package legacybridge.facade;

import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.NonNullList;
import legacybridge.v1122.net.minecraftforge.oredict.OreDictionary;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OreDictionaryTest {
    @Test
    void registerAndLookUp() {
        NonNullList ores = OreDictionary.getOres("testIngotCopper");
        assertTrue(ores.isEmpty());                                                  // unknown name: empty, never null
        OreDictionary.registerOre("testIngotCopper", new ItemStack(Items.field_151034_e, 1, 2));
        OreDictionary.registerOre("testIngotCopper", new ItemStack(Items.field_151034_e, 5, 2)); // same item+damage: ignored
        assertEquals(1, ores.size());                                                // the earlier list is live
        assertEquals(1, ((ItemStack) ores.get(0)).func_190916_E());                  // a copy of the registered stack
        assertThrows(UnsupportedOperationException.class, () -> ores.add(ItemStack.field_190927_a));

        int id = OreDictionary.getOreID("testIngotCopper");
        assertArrayEquals(new int[]{id}, OreDictionary.getOreIDs(new ItemStack(Items.field_151034_e, 1, 2)));
        assertEquals(0, OreDictionary.getOreIDs(new ItemStack(Items.field_151034_e, 1, 3)).length);

        OreDictionary.registerOre("testAnyStone", new ItemStack(Blocks.field_150348_b, 1, OreDictionary.WILDCARD_VALUE));
        int anyStone = OreDictionary.getOreID("testAnyStone"); // wildcard matches any damage (Forge's own "stone" names are there too)
        assertTrue(java.util.Arrays.stream(OreDictionary.getOreIDs(new ItemStack(Blocks.field_150348_b, 1, 4))).anyMatch(i -> i == anyStone));
        assertEquals("Unknown", OreDictionary.getOreName(-1));
        assertSame(OreDictionary.EMPTY_LIST, OreDictionary.getOres("neverRegisteredName", false));
    }

    @Test
    void nonNullList() {
        NonNullList<String> fixed = NonNullList.func_191197_a(3, "x");
        fixed.set(1, "y");
        fixed.clear();                                                               // fixed size: back to the fill value
        assertEquals(java.util.List.of("x", "x", "x"), fixed);
        assertThrows(NullPointerException.class, () -> NonNullList.func_191196_a().add(null));
    }

    /** UniDict reads these private fields by reflection and edits the lists in place. */
    @Test
    void forgeShapeForUniDict() throws Exception {
        OreDictionary.registerOre("testUdOre", new ItemStack(Items.field_151034_e, 1, 7));
        int id = OreDictionary.getOreID("testUdOre");
        var un = (java.util.List<?>) field("idToStackUn");
        assertSame(un.get(id), OreDictionary.getOres("testUdOre"));                  // one cached view, same identity every call
        var idToStack = (java.util.List<java.util.List<ItemStack>>) field("idToStack");
        int key = legacybridge.v1122.net.minecraft.item.Item.func_150891_b(Items.field_151034_e);
        var stackToId = (java.util.Map<Integer, java.util.List<Integer>>) field("stackToId");
        if (key > 0) assertEquals(java.util.List.of(id), stackToId.get(key | (7 + 1) << 16));
        idToStack.get(id).clear();                                                   // UniDict edits the live list...
        assertEquals(0, OreDictionary.getOres("testUdOre").size());                  // ...and the view follows
        OreDictionary.rebakeMap();
        assertEquals(0, OreDictionary.getOreIDs(new ItemStack(Items.field_151034_e, 1, 7)).length);
        assertEquals("testUdOre", new legacybridge.v1122.net.minecraftforge.oredict.OreIngredient("testUdOre").oreName);
    }

    private static Object field(String name) throws Exception {
        var f = OreDictionary.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }
}
