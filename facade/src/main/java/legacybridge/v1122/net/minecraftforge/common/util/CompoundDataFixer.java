package legacybridge.v1122.net.minecraftforge.common.util;

public class CompoundDataFixer extends legacybridge.v1122.net.minecraft.util.datafix.DataFixer {
    /** shortcut: the bridge never versions NBT, so mods' fixers are accepted and not run; add a version number + run them if an old save ever needs it */
    public ModFixs init(String modId, int version) { return new ModFixs(); }
    public CompoundDataFixer() { super(); }
    @Override public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_188257_a(legacybridge.v1122.net.minecraft.util.datafix.IFixType type, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound data) { return data; }
}
