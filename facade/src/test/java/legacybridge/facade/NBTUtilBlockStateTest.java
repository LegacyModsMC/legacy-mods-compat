package legacybridge.facade;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.nbt.NBTUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NBTUtilBlockStateTest {
    @Test
    void vanillaStateRoundTrips() {
        IBlockState granite = Blocks.field_150348_b.func_176203_a(1); // stone, meta 1: granite
        NBTTagCompound tag = NBTUtil.func_190009_a(new NBTTagCompound(), granite);
        assertEquals("minecraft:stone", tag.func_74779_i("Name"));
        assertEquals("granite", tag.func_74775_l("Properties").func_74779_i("variant"));
        assertSame(granite, NBTUtil.func_190008_d(tag));
    }

    @Test
    void unknownBlockReadsAsAir() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.func_74778_a("Name", "nomod:nothing");
        assertSame(Blocks.field_150350_a.func_176223_P(), NBTUtil.func_190008_d(tag));
    }
}
