// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DifficultyInstance {
    private final float clamped;
    public DifficultyInstance() { this(0); }
    public DifficultyInstance(float clamped) { this.clamped = clamped; }
    // ---- added by tools/stubgen --merge
    /** getClampedAdditionalDifficulty: 0..1 */
    public float func_180170_c() { return clamped; }
}
