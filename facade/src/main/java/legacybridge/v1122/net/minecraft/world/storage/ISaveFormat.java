package legacybridge.v1122.net.minecraft.world.storage;

public interface ISaveFormat {
    /** getFile: a file of a world's save (the running one's) */
    default java.io.File func_186352_b(String save, String name) { return new java.io.File(legacybridge.v1122.net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory(), name); }
}
