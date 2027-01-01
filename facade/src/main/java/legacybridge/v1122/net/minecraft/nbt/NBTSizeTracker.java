package legacybridge.v1122.net.minecraft.nbt;

public class NBTSizeTracker {
    public static NBTSizeTracker field_152451_a = new NBTSizeTracker(Long.MAX_VALUE); // INFINITE
    public final long legacyBridgeMax;
    protected NBTSizeTracker() { this(Long.MAX_VALUE); }
    public NBTSizeTracker(long max) { legacyBridgeMax = max; }
}
