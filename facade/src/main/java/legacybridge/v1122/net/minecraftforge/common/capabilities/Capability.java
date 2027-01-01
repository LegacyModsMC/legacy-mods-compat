package legacybridge.v1122.net.minecraftforge.common.capabilities;

import legacybridge.v1122.net.minecraft.nbt.NBTBase;
import legacybridge.v1122.net.minecraft.util.EnumFacing;

/** Forge 1.12.2's capability: a name (the interface's class name), its NBT storage and a factory for the default instance. */
public class Capability<T> {
    private final String name;
    private final IStorage<T> storage;
    private final java.util.concurrent.Callable<? extends T> factory;

    Capability(String name, IStorage<T> storage, java.util.concurrent.Callable<? extends T> factory) {
        this.name = name;
        this.storage = storage;
        this.factory = factory;
    }
    protected Capability() { this(null, null, null); }

    public String getName() { return name; }
    public IStorage<T> getStorage() { return storage; }
    public void readNBT(T instance, EnumFacing side, NBTBase nbt) { storage.readNBT(this, instance, side, nbt); }
    public NBTBase writeNBT(T instance, EnumFacing side) { return storage.writeNBT(this, instance, side); }
    public T getDefaultInstance() {
        try { return factory == null ? null : factory.call(); } catch (Exception e) { throw new RuntimeException(e); }
    }
    public <R> R cast(T instance) { return (R) instance; }
    @Override public String toString() { return "Capability[" + name + "]"; }

    public interface IStorage<T> {
        NBTBase writeNBT(Capability<T> capability, T instance, EnumFacing side);
        void readNBT(Capability<T> capability, T instance, EnumFacing side, NBTBase nbt);
    }
}
