package legacybridge.facade;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class UpdateTagTest {
    static class Saves extends TileEntity {
        @Override public NBTTagCompound func_189515_b(NBTTagCompound t) { super.func_189515_b(t); t.func_74768_a("stored", 1); return t; }
    }

    /** 1.12.2's getUpdateTag is the id and place only: the mod's saved data stays on the server unless it sends it. */
    @Test void updateTagHasNoSavedData() { assertFalse(new Saves().func_189517_E_().func_74764_b("stored")); }
}
