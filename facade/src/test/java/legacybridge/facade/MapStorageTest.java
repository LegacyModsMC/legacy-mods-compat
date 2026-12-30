package legacybridge.facade;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.world.storage.MapStorage;
import legacybridge.v1122.net.minecraft.world.storage.WorldSavedData;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

class MapStorageTest {
    public static class Counter extends WorldSavedData {
        int n;
        public Counter(String name) { super(name); }
        @Override public void func_76184_a(NBTTagCompound nbt) { n = nbt.func_74762_e("n"); }
        @Override public NBTTagCompound func_189551_b(NBTTagCompound nbt) { nbt.func_74768_a("n", n); return nbt; }
    }

    @Test
    void keepsDataAndDirtyFlagWithoutAFolder() {
        MapStorage memory = new MapStorage((java.nio.file.Path) null);
        assertNull(memory.func_75742_a(Counter.class, "wires"));
        Counter c = new Counter("wires");
        memory.func_75745_a("wires", c);
        assertSame(c, memory.func_75742_a(Counter.class, "wires"));
        assertFalse(c.func_76188_b());
        c.func_76185_a();
        memory.func_75744_a(); // nothing to write to: stays dirty
        assertTrue(c.func_76188_b());
    }
    // writing and reading the file needs the game's NBT encoder: checked in the smoke (worldgen section, savedData)
}
