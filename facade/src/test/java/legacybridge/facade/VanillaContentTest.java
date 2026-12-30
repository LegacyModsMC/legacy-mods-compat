package legacybridge.facade;

import legacybridge.v1122.net.minecraft.block.BlockOldLeaf;
import legacybridge.v1122.net.minecraft.block.SoundType;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class VanillaContentTest {
    @Test
    void everyVanillaConstantTheModsUseExists() throws Exception {
        for (Class<?> holder : new Class<?>[]{Blocks.class, Items.class})
            for (Field f : holder.getFields())
                assertNotNull(f.get(null), holder.getSimpleName() + "." + f.getName());
    }

    @Test
    void entriesCarryVanillaProperties() throws Exception {
        assertEquals(new ResourceLocation("minecraft:stone"), Blocks.field_150348_b.getRegistryName());
        assertEquals(1.5F, get(legacybridge.v1122.net.minecraft.block.Block.class, Blocks.field_150348_b, "field_149782_v")); // hardness
        assertInstanceOf(BlockOldLeaf.class, Blocks.field_150362_t);
        assertEquals(legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.INVISIBLE, Blocks.field_150350_a.func_176223_P().func_185901_i()); // air has no model
        assertEquals(legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.LIQUID, Blocks.field_150355_j.func_176223_P().func_185901_i());
        assertEquals(SoundType.field_185850_c, get(legacybridge.v1122.net.minecraft.block.Block.class, Blocks.field_150362_t, "field_149762_H")); // leaves: PLANT
        assertEquals(1, Items.field_151009_A.field_77777_bU);                           // mushroom stew stacks to 1
        assertNotSame(Items.field_190931_a, Item.func_150898_a(Blocks.field_150348_b));  // stone has its own ItemBlock
        assertSame(Items.field_190931_a, Item.func_150898_a(Blocks.field_150480_ab));    // fire has none: AIR, as 1.12.2
    }

    @Test
    void vanillaArmourHasItsMaterialAndSlot() {
        for (Object o : Item.field_150901_e) if (o instanceof legacybridge.v1122.net.minecraft.item.ItemArmor a && a.getRegistryName().func_110624_b().equals("minecraft")) {
            assertNotNull(a.func_82812_d(), a.getRegistryName().toString());
            assertNotNull(a.field_77881_a, a.getRegistryName().toString());
        }
        var chest = (legacybridge.v1122.net.minecraft.item.ItemArmor) Items.field_151030_Z; // iron
        assertEquals(6, chest.field_77879_b);
        assertEquals(240, chest.func_77612_l());
        assertEquals(9, chest.func_77619_b());
    }

    @Test
    void vanillaBlocksHaveVanillaStatesAndMetadata() {
        var stone = Blocks.field_150348_b;
        assertEquals(7, stone.func_176194_O().func_177619_a().size());            // stone, granite, ... smooth andesite
        assertEquals(3, stone.func_176201_c(stone.func_176203_a(3)));             // diorite round-trips
        assertEquals(0, stone.func_176201_c(stone.func_176223_P()));
        assertSame(stone.func_176203_a(0), stone.func_176203_a(15));              // unused meta -> stone, as vanilla

        var grass = Blocks.field_150329_H;                                          // tallgrass: what IC2 asks for
        var fern = grass.func_176223_P().func_177226_a(legacybridge.v1122.net.minecraft.block.BlockTallGrass.field_176497_a,
                legacybridge.v1122.net.minecraft.block.BlockTallGrass.EnumType.FERN);
        assertEquals(2, grass.func_176201_c(fern));
        assertSame(legacybridge.v1122.net.minecraft.block.BlockTallGrass.EnumType.DEAD_BUSH,
                grass.func_176223_P().func_177229_b(legacybridge.v1122.net.minecraft.block.BlockTallGrass.field_176497_a)); // default: dead bush, as vanilla

        var rail = Blocks.field_150318_D;                                           // golden rail rejects meta 6, as vanilla
        assertThrows(IllegalArgumentException.class, () -> rail.func_176203_a(6));
    }

    @Test
    void registryViews() {   // own registries: other tests reset ForgeRegistries
        var blocks = new legacybridge.facade.registry.LegacyRegistry<>("test:blocks", legacybridge.v1122.net.minecraft.block.Block.class);
        var air = new legacybridge.v1122.net.minecraft.block.Block(legacybridge.v1122.net.minecraft.block.material.Material.field_151579_a);
        var rock = new legacybridge.v1122.net.minecraft.block.Block(legacybridge.v1122.net.minecraft.block.material.Material.field_151576_e);
        air.setRegistryName("minecraft:air");
        rock.setRegistryName("minecraft:rock");
        blocks.register(air);
        blocks.register(rock);
        var view = new legacybridge.facade.registry.NamespacedView(blocks, new ResourceLocation("minecraft:air"));
        assertSame(rock, view.func_82594_a(new ResourceLocation("minecraft:rock")));
        assertSame(air, view.func_82594_a(new ResourceLocation("nomod:nothing")));            // unknown -> default
        assertEquals(new ResourceLocation("minecraft:rock"), view.func_177774_c(rock));
        assertEquals(2, view.func_148742_b().size());
        var items = new legacybridge.facade.registry.NamespacedView(new legacybridge.facade.registry.LegacyRegistry<>("test:items", Item.class), null);
        assertNull(items.func_82594_a(new ResourceLocation("nomod:nothing")));
        assertThrows(UnsupportedOperationException.class, () -> items.func_82595_a(new ResourceLocation("a:b"), new Item()));
        assertInstanceOf(legacybridge.facade.registry.NamespacedView.class, legacybridge.v1122.net.minecraft.block.Block.field_149771_c);
    }

    @Test
    void vanillaSmelting() {
        var furnace = legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a();
        var ironOre = new legacybridge.v1122.net.minecraft.item.ItemStack(Item.func_150898_a(Blocks.field_150366_p));
        assertSame(Items.field_151042_j, furnace.func_151395_a(ironOre).func_77973_b());                // iron ingot
        assertEquals(0.7F, furnace.func_151398_b(furnace.func_151395_a(ironOre)));
        assertTrue(furnace.func_151395_a(new legacybridge.v1122.net.minecraft.item.ItemStack(Items.field_151034_e)).func_190926_b()); // apple: none
        assertTrue(furnace.func_77599_b().size() >= 67);
    }

    @Test
    void dyeColours() {
        var red = legacybridge.v1122.net.minecraft.item.EnumDyeColor.RED;
        assertEquals(1, red.func_176767_b());                       // red dye is meta 1
        assertEquals(15, legacybridge.v1122.net.minecraft.item.EnumDyeColor.WHITE.func_176767_b());
        assertEquals(176 / 255.0F, red.func_193349_f()[0], 1e-6);   // 11546150 = 0xB02E26
    }

    @Test
    void generatedPropertyConstantsGetTheVanillaProperty() {
        var facing = legacybridge.v1122.net.minecraft.block.BlockChest.field_176459_a; // a --merge stub field, filled from the vanilla table
        assertNotNull(facing);
        assertTrue(Blocks.field_150486_ae.func_176223_P().func_177228_b().containsKey(facing));
        assertEquals(4, facing.func_177700_c().size()); // horizontal facings only
    }

    private static Object get(Class<?> owner, Object o, String field) throws Exception {
        Field f = owner.getDeclaredField(field);
        f.setAccessible(true);
        return f.get(o);
    }

    /** A mod's enchanting machine: books and fishing rods can be enchanted too, not only tools and armour. */
    @Test void booksAndRodsCanBeEnchanted() {
        for (var item : new legacybridge.v1122.net.minecraft.item.Item[] {legacybridge.v1122.net.minecraft.init.Items.field_151122_aG, legacybridge.v1122.net.minecraft.init.Items.field_151112_aM, legacybridge.v1122.net.minecraft.init.Items.field_151048_u}) {
            var stack = new legacybridge.v1122.net.minecraft.item.ItemStack(item);
            assertTrue(stack.func_77956_u() && !legacybridge.v1122.net.minecraft.enchantment.EnchantmentHelper.func_77513_b(new java.util.Random(1), stack, 20, false).isEmpty(), item.getRegistryName().toString());
        }
    }
}
