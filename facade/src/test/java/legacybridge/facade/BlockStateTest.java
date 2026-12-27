package legacybridge.facade;

import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.material.MapColor;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.properties.PropertyBool;
import legacybridge.v1122.net.minecraft.block.properties.PropertyDirection;
import legacybridge.v1122.net.minecraft.block.properties.PropertyEnum;
import legacybridge.v1122.net.minecraft.block.properties.PropertyInteger;
import legacybridge.v1122.net.minecraft.block.state.BlockStateContainer;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.IStringSerializable;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BlockStateTest {
    public enum Tier implements IStringSerializable {
        LOW, MID, HIGH;
        public String func_176610_l() { return name().toLowerCase(); }
    }

    static final PropertyEnum<Tier> TYPE = PropertyEnum.func_177709_a("type", Tier.class);
    static final PropertyDirection FACING = PropertyDirection.func_177714_a("facing");
    static final PropertyBool ACTIVE = PropertyBool.func_177716_a("active");

    /** Shaped like a typical 1.12.2 mod block: properties, meta <-> state mapping. */
    public static class TieredBlock extends Block {
        public TieredBlock() {
            super(Material.field_151573_f); // IRON
            func_180632_j(field_176227_L.func_177621_b().func_177226_a(TYPE, Tier.MID));
            func_149711_c(3.0F);
        }
        @Override protected BlockStateContainer func_180661_e() { return new BlockStateContainer(this, new IProperty[]{TYPE, FACING, ACTIVE}); }
        @Override public IBlockState func_176203_a(int meta) { return func_176223_P().func_177226_a(TYPE, Tier.values()[meta % 3]); }
        @Override public int func_176201_c(IBlockState s) { return ((Tier) s.func_177229_b(TYPE)).ordinal(); }
    }

    @Test
    void stateContainerHasEveryCombination() {
        TieredBlock b = new TieredBlock();
        assertEquals(3 * 6 * 2, b.func_176194_O().func_177619_a().size());
        IBlockState def = b.func_176223_P();
        assertEquals(Tier.MID, def.func_177229_b(TYPE));
        IBlockState east = def.func_177226_a(FACING, EnumFacing.EAST);
        assertNotSame(def, east);
        assertSame(east, def.func_177226_a(FACING, EnumFacing.EAST), "states are canonical: same values -> same object");
        assertSame(def, east.func_177226_a(FACING, def.func_177229_b(FACING)));
        assertSame(def, def.func_177226_a(TYPE, Tier.MID), "setting the current value returns this");
        assertSame(b, east.func_177230_c());
        assertEquals(List.of("active", "facing", "type"),
                def.func_177228_b().keySet().stream().map(p -> ((IProperty<?>) p).func_177701_a()).toList(), "properties sorted by name");
    }

    @Test
    void invalidUseFailsLike1122() {
        TieredBlock b = new TieredBlock();
        IBlockState def = b.func_176223_P();
        PropertyBool other = PropertyBool.func_177716_a("other");
        assertThrows(IllegalArgumentException.class, () -> def.func_177229_b(other));
        assertThrows(IllegalArgumentException.class, () -> def.func_177226_a(other, true));
        assertThrows(IllegalArgumentException.class, () -> new BlockStateContainer(b, new IProperty[]{PropertyBool.func_177716_a("Bad-Name")}));
        assertThrows(IllegalArgumentException.class, () -> PropertyInteger.func_177719_a("n", 5, 5));
        Block plain = new Block(Material.field_151576_e);
        assertEquals(0, plain.func_176201_c(plain.func_176223_P()));
        assertThrows(IllegalArgumentException.class, () -> plain.func_176201_c(def), "state with properties and no meta mapping");
    }

    @Test
    void metaRoundTripAndHarvestLevels() {
        TieredBlock b = new TieredBlock();
        for (int m = 0; m < 3; m++) assertEquals(m, b.func_176201_c(b.func_176203_a(m)));
        b.setHarvestLevel("pickaxe", 2);
        assertEquals("pickaxe", b.getHarvestTool(b.func_176203_a(1)));
        assertEquals(2, b.getHarvestLevel(b.func_176203_a(2)));
    }

    @Test
    void blockDefaultsMatch1122() {
        Block rock = new Block(Material.field_151576_e).func_149711_c(1.5F).func_149752_b(10.0F).func_149663_c("thing");
        assertEquals(1.5F, rock.func_176195_g(rock.func_176223_P(), null, null));
        assertSame(Material.field_151576_e, rock.func_176223_P().func_185904_a());
        assertSame(MapColor.field_151665_m, rock.func_180659_g(rock.func_176223_P(), null, null), "ROCK maps to STONE colour");
        assertTrue(rock.func_149730_j(rock.func_176223_P()), "opaque full cube");
        assertEquals(255, rock.func_149717_k(rock.func_176223_P()));
        assertEquals("tile.thing", rock.func_149739_a());
        assertEquals(0.6F, rock.field_149765_K);
    }

    @Test
    void materialTableMatchesReference() {
        assertTrue(Material.field_151586_h.func_76224_d(), "WATER is liquid");
        assertFalse(Material.field_151586_h.func_76230_c(), "WATER doesn't block movement");
        assertTrue(Material.field_151586_h.func_76222_j(), "WATER replaceable");
        assertFalse(Material.field_151592_s.func_76218_k(), "GLASS translucent -> not opaque");
        assertFalse(Material.field_151576_e.func_76229_l(), "ROCK requires a tool");
        assertTrue(Material.field_151575_d.func_76217_h(), "WOOD burns");
        assertFalse(Material.field_151569_G.func_76230_c(), "WEB doesn't block movement");
        assertEquals(10987431, MapColor.field_151668_h.field_76291_p, "IRON colour");
        assertSame(MapColor.field_151668_h, MapColor.field_76281_a[6]);
    }
}
