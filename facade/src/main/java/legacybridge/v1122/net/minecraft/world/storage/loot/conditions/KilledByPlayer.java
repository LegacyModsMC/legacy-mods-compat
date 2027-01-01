// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot.conditions;

public class KilledByPlayer implements LootCondition {
    private final boolean inverse;
    public KilledByPlayer(boolean inverse) { this.inverse = inverse; }
    protected KilledByPlayer() { this(false); }
    @Override public boolean legacyBridgeTest(java.util.Random rand, boolean byPlayer, int looting) { return byPlayer != inverse; }
}
