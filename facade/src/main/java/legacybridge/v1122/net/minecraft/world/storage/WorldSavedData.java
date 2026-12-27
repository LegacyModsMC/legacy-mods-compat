package legacybridge.v1122.net.minecraft.world.storage;

/** 1.12.2's named, saved per-world data (MapStorage keeps and saves it). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class WorldSavedData implements legacybridge.v1122.net.minecraftforge.common.util.INBTSerializable {
    /** mapName */
    public final java.lang.String field_76190_i;
    private boolean dirty;
    public WorldSavedData(java.lang.String name) { this.field_76190_i = name; }
    /** readFromNBT */
    public abstract void func_76184_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt);
    /** writeToNBT */
    public abstract legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_189551_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt);
    /** markDirty */
    public void func_76185_a() { dirty = true; }
    /** setDirty */
    public void func_76186_a(boolean d) { dirty = d; }
    /** isDirty */
    public boolean func_76188_b() { return dirty; }
    public void deserializeNBT(legacybridge.v1122.net.minecraft.nbt.NBTBase nbt) { func_76184_a((legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) nbt); }
    public legacybridge.v1122.net.minecraft.nbt.NBTBase serializeNBT() { return func_189551_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()); }
}
