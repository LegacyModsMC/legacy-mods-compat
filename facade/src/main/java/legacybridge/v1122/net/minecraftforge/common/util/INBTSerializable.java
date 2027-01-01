package legacybridge.v1122.net.minecraftforge.common.util;

public interface INBTSerializable<T> {
    default legacybridge.v1122.net.minecraft.nbt.NBTBase serializeNBT() {
        legacybridge.facade.Stub.hit("INBTSerializable.serializeNBT()Lnet/minecraft/nbt/NBTBase;");
        return null;
    }
    default void deserializeNBT(legacybridge.v1122.net.minecraft.nbt.NBTBase p0) {
        legacybridge.facade.Stub.hit("INBTSerializable.deserializeNBT(Lnet/minecraft/nbt/NBTBase;)V");
    }
}
