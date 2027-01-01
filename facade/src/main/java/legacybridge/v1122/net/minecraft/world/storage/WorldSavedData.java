package legacybridge.v1122.net.minecraft.world.storage;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;

/** 1.12.2's named, saved per-world data (MapStorage keeps and saves it). */
public abstract class WorldSavedData implements legacybridge.v1122.net.minecraftforge.common.util.INBTSerializable {
    /** mapName */
    public final String field_76190_i;
    private boolean dirty;
    public WorldSavedData(String name) { this.field_76190_i = name; }
    /** readFromNBT */
    public abstract void func_76184_a(NBTTagCompound nbt);
    /** writeToNBT */
    public abstract NBTTagCompound func_189551_b(NBTTagCompound nbt);
    /** markDirty */
    public void func_76185_a() { dirty = true; }
    /** setDirty */
    public void func_76186_a(boolean d) { dirty = d; }
    /** isDirty */
    public boolean func_76188_b() { return dirty; }
    public void deserializeNBT(legacybridge.v1122.net.minecraft.nbt.NBTBase nbt) { func_76184_a((NBTTagCompound) nbt); }
    public legacybridge.v1122.net.minecraft.nbt.NBTBase serializeNBT() { return func_189551_b(new NBTTagCompound()); }
}
