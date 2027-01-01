package legacybridge.v1122.net.minecraft.village;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;

public class VillageCollection extends legacybridge.v1122.net.minecraft.world.storage.WorldSavedData {
    /** getVillageList. shortcut: today's villages (bell and beds) are not shown to mods; fill it when a mod needs them */
    public java.util.List func_75540_b() { return java.util.List.of(); }
    public VillageCollection() { super("villages"); }
    public void func_76184_a(NBTTagCompound nbt) {}
    public NBTTagCompound func_189551_b(NBTTagCompound nbt) { return nbt; }
}
