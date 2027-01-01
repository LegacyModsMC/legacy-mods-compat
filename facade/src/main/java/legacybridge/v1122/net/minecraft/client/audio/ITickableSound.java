package legacybridge.v1122.net.minecraft.client.audio;

public interface ITickableSound extends ISound, legacybridge.v1122.net.minecraft.util.ITickable {
    /** isDonePlaying */
    default boolean func_147667_k() { return false; }
}
