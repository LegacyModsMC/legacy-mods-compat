package legacybridge.facade;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TileDataTest {
    @Test
    void tileDataIsCreatedOnUseAndSurvivesSaveAndLoad() {
        TileEntity a = new TileEntity() {};
        assertSame(a.getTileData(), a.getTileData());
        a.getTileData().func_74778_a("texture", "oak");
        NBTTagCompound saved = a.func_189515_b(new NBTTagCompound());
        TileEntity b = new TileEntity() {};
        b.func_145839_a(saved);
        assertEquals("oak", b.getTileData().func_74779_i("texture"));
        assertFalse(new TileEntity() {}.func_189515_b(new NBTTagCompound()).func_74764_b("ForgeData"), "untouched data isn't saved");
    }
}
