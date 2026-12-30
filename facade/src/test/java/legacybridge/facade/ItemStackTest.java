package legacybridge.facade;

import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemStackTest {
    @Test
    void emptyStacks() {
        assertTrue(ItemStack.field_190927_a.func_190926_b());
        assertSame(Items.field_190931_a, ItemStack.field_190927_a.func_77973_b());
        assertTrue(new ItemStack((Item) null).func_190926_b());
        assertTrue(new ItemStack(Items.field_151034_e, 0).func_190926_b());
        assertEquals(0, new ItemStack(Items.field_151034_e, 0).func_190916_E());
        assertTrue(new ItemStack(Blocks.field_150480_ab).func_190926_b()); // fire has no item: AIR
    }

    /** An item model's overrides: the last whose values are all reached, as 1.12.2. */
    @Test
    void modelOverrides() {
        var key = new legacybridge.v1122.net.minecraft.util.ResourceLocation("tt:level");
        var list = new legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList(java.util.List.of(new legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverride(new legacybridge.v1122.net.minecraft.util.ResourceLocation("tt:low"), java.util.Map.of(key, 1F)),
                new legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverride(new legacybridge.v1122.net.minecraft.util.ResourceLocation("tt:high"), java.util.Map.of(key, 5F))));
        float[] level = {0};
        var item = new Item();
        item.func_185043_a(key, new legacybridge.v1122.net.minecraft.item.IItemPropertyGetter() {
            @Override public float func_185085_a(ItemStack s, legacybridge.v1122.net.minecraft.world.World w, legacybridge.v1122.net.minecraft.entity.EntityLivingBase e) { return level[0]; }
        });
        var stack = new ItemStack(item);
        assertNull(list.func_188021_a(stack, null, null));
        level[0] = 3;
        assertEquals("tt:low", list.func_188021_a(stack, null, null).toString());
        level[0] = 5;
        assertEquals("tt:high", list.func_188021_a(stack, null, null).toString());
    }

    @Test
    void aGivenNameShows() {
        ItemStack s = new ItemStack(Items.field_151034_e);
        assertEquals("Lunch", s.func_151001_c("Lunch").func_82833_r());
        s.func_135074_t();
        assertFalse(s.func_82837_s());
    }

    @Test
    void countDamageSplitCopy() {
        ItemStack s = new ItemStack(Blocks.field_150348_b, 10, 3);
        assertSame(Item.func_150898_a(Blocks.field_150348_b), s.func_77973_b());
        assertEquals(3, s.func_77960_j());
        ItemStack part = s.func_77979_a(4);
        assertEquals(4, part.func_190916_E());
        assertEquals(6, s.func_190916_E());
        s.func_190918_g(6);
        assertTrue(s.func_190926_b());
        assertEquals(0, new ItemStack(Items.field_151034_e, 1, -5).func_77952_i()); // negative damage clamps to 0

        ItemStack a = new ItemStack(Items.field_151034_e, 2, 1);
        assertTrue(ItemStack.func_77989_b(a, a.func_77946_l()));
        assertFalse(ItemStack.func_77989_b(a, new ItemStack(Items.field_151034_e, 3, 1)));
        assertTrue(a.func_77969_a(new ItemStack(Items.field_151034_e, 3, 1)));      // isItemEqual ignores count
        assertFalse(a.func_77969_a(new ItemStack(Items.field_151034_e, 2, 0)));
        assertTrue(ItemStack.func_77989_b(ItemStack.field_190927_a, new ItemStack((Item) null)));
    }

    @Test
    void stacksAskTheirItemForCapabilities() {
        var cap = legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY;
        var handler = (legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandlerItem) java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandlerItem.class}, (o, m, a) -> null);
        Item cell = new Item() {
            @Override public legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider initCapabilities(ItemStack stack, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
                return new legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider() {
                    @Override public boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability c, legacybridge.v1122.net.minecraft.util.EnumFacing f) { return c == cap; }
                    @Override public Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability c, legacybridge.v1122.net.minecraft.util.EnumFacing f) { return c == cap ? handler : null; }
                };
            }
        };
        assertSame(handler, legacybridge.v1122.net.minecraftforge.fluids.FluidUtil.getFluidHandler(new ItemStack(cell)));
        assertNull(legacybridge.v1122.net.minecraftforge.fluids.FluidUtil.getFluidHandler(new ItemStack(Items.field_151034_e))); // apple: none
        assertFalse(new ItemStack(cell, 0).hasCapability(cap, null));                                                         // empty stack: none
    }

    @Test
    void ingredients() {
        var empty = legacybridge.v1122.net.minecraft.item.crafting.Ingredient.field_193370_a;
        assertTrue(empty.apply(ItemStack.field_190927_a));
        assertFalse(empty.apply(new ItemStack(Items.field_151034_e)));
        var anyStone = new legacybridge.v1122.net.minecraft.item.crafting.Ingredient(new ItemStack(Blocks.field_150348_b, 1, 32767)) {};
        assertTrue(anyStone.apply(new ItemStack(Blocks.field_150348_b, 1, 3)));   // wildcard meta
        assertFalse(anyStone.apply(new ItemStack(Items.field_151034_e)));
        assertTrue(anyStone.isSimple());
    }

    @Test
    void stackLimits() {
        assertEquals(1, new ItemStack(new Item().func_77625_d(1)).func_77976_d());
        assertEquals(1, new ItemStack(new Item() { @Override public int func_77639_j() { return 1; } }).func_77976_d(), "the old getItemStackLimit()");
    }

    @Test
    void linkQueries() {
        var pairs = legacybridge.v1122.org.apache.http.client.utils.URLEncodedUtils.parse("a=1%202&b&c=", java.nio.charset.StandardCharsets.UTF_8);
        assertEquals("[a=1 2, b=null, c=]", pairs.stream().map(p -> p.getName() + "=" + p.getValue()).toList().toString());
    }
}
