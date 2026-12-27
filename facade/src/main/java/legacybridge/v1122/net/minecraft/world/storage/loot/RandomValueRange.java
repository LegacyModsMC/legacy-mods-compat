// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RandomValueRange {
    public final float field_186514_a, field_186515_b; // min, max
    public RandomValueRange(float min, float max) { field_186514_a = min; field_186515_b = max; }
    public RandomValueRange(float value) { this(value, value); }
    protected RandomValueRange() { this(0F); }
    /** generateFloat */
    public float legacyBridgeRoll(java.util.Random rand) { return field_186514_a >= field_186515_b ? field_186514_a : field_186514_a + rand.nextFloat() * (field_186515_b - field_186514_a); }
    /** generateInt: both ends are possible */
    public int legacyBridgeRollInt(java.util.Random rand) { int lo = (int) field_186514_a, hi = (int) field_186515_b; return hi <= lo ? lo : lo + rand.nextInt(hi - lo + 1); }
}
