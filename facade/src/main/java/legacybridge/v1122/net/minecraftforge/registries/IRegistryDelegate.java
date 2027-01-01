package legacybridge.v1122.net.minecraftforge.registries;

public interface IRegistryDelegate<T> {
    Object get();
    default legacybridge.v1122.net.minecraft.util.ResourceLocation name() { return null; }
}
