package legacybridge.v1122.net.minecraft.world;

public class LockCode {
    public static final LockCode field_180162_a = new LockCode("");
    private final String lock;
    public LockCode(String code) { lock = code; }
    public boolean func_180160_a() { return lock == null || lock.isEmpty(); }
    public String func_180159_b() { return lock; }
}
