package legacybridge.v1122.net.minecraft.world;

public class DifficultyInstance {
    private final float clamped;
    public DifficultyInstance() { this(0); }
    public DifficultyInstance(float clamped) { this.clamped = clamped; }
    /** getClampedAdditionalDifficulty: 0..1 */
    public float func_180170_c() { return clamped; }
}
