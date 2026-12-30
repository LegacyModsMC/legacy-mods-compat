// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.storage;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ISaveFormat {
    default void func_75800_d() {
        legacybridge.facade.Stub.hit("ISaveFormat.func_75800_d()V");
    }
    default legacybridge.v1122.net.minecraft.world.storage.WorldInfo func_75803_c(java.lang.String p0) {
        legacybridge.facade.Stub.hit("ISaveFormat.func_75803_c(Ljava/lang/String;)Lnet/minecraft/world/storage/WorldInfo;");
        return null;
    }
    default boolean func_75802_e(java.lang.String p0) {
        legacybridge.facade.Stub.hit("ISaveFormat.func_75802_e(Ljava/lang/String;)Z");
        return false;
    }
    /** getFile: a file of a world's save (the running one's) */
    default java.io.File func_186352_b(java.lang.String save, java.lang.String name) { return new java.io.File(legacybridge.v1122.net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory(), name); }
}
