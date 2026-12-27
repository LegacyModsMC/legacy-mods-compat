package legacybridge.facade;

import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.properties.PropertyBool;
import legacybridge.v1122.net.minecraft.block.state.BlockStateContainer;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraftforge.common.property.ExtendedBlockState;
import legacybridge.v1122.net.minecraftforge.common.property.IExtendedBlockState;
import legacybridge.v1122.net.minecraftforge.common.property.IUnlistedProperty;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExtendedBlockStateTest {
    static final PropertyBool ON = PropertyBool.func_177716_a("on");
    static final IUnlistedProperty<String> LOOK = new IUnlistedProperty<>() {
        public String getName() { return "look"; }
        public boolean isValid(String v) { return true; }
        public Class<String> getType() { return String.class; }
        public String valueToString(String v) { return v; }
    };

    /** Like BuildCraft's pipe holder: listed properties optional, an unlisted one for drawing. */
    static class Pipe extends Block {
        Pipe() { super(Material.field_151573_f); }
        @Override protected BlockStateContainer func_180661_e() { return new ExtendedBlockState(this, new IProperty[0], new IUnlistedProperty[]{LOOK}); }
    }
    static class SwitchPipe extends Block {
        SwitchPipe() { super(Material.field_151573_f); }
        @Override protected BlockStateContainer func_180661_e() { return new ExtendedBlockState(this, new IProperty[]{ON}, new IUnlistedProperty[]{LOOK}); }
    }

    @Test
    void noListedPropertiesStillHasABaseState() {
        IBlockState base = new Pipe().func_176223_P();
        assertTrue(base instanceof IExtendedBlockState);
        var drawn = ((IExtendedBlockState) base).withProperty(LOOK, "joined");
        assertEquals("joined", drawn.getValue(LOOK));
        assertSame(base, drawn.getClean());
        assertNull(((IExtendedBlockState) base).getValue(LOOK));
        assertSame(base, drawn.withProperty(LOOK, null)); // no unlisted values left: the clean state
    }

    @Test
    void listedChangesKeepUnlistedValues() {
        IBlockState base = new SwitchPipe().func_176223_P();
        var drawn = ((IExtendedBlockState) base).withProperty(LOOK, "x");
        assertSame(drawn, drawn.func_177226_a(ON, base.func_177229_b(ON))); // unchanged value: the same state
        IBlockState flipped = drawn.func_177226_a(ON, !(Boolean) base.func_177229_b(ON));
        assertEquals(!(Boolean) base.func_177229_b(ON), flipped.func_177229_b(ON));
        assertEquals("x", ((IExtendedBlockState) flipped).getValue(LOOK));
        assertSame(base.func_177226_a(ON, !(Boolean) base.func_177229_b(ON)), ((IExtendedBlockState) flipped).getClean());
    }
}
