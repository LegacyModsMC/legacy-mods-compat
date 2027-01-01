// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot.functions;

public class SetMetadata extends LootFunction {
    private final legacybridge.v1122.net.minecraft.world.storage.loot.RandomValueRange data;
    public SetMetadata(legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions, legacybridge.v1122.net.minecraft.world.storage.loot.RandomValueRange data) { super(conditions); this.data = data; }
    protected SetMetadata() { this(null, null); }
    @Override protected legacybridge.v1122.net.minecraft.item.ItemStack run(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.Random rand, int looting) { stack.func_77964_b(data.legacyBridgeRollInt(rand)); return stack; }
}
