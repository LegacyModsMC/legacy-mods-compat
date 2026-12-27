// Started as a GENERATED STUB (tools/stubgen); constructor hand-implemented. Other members are stubs.
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemLeaves extends legacybridge.v1122.net.minecraft.item.ItemBlock {
    public ItemLeaves(legacybridge.v1122.net.minecraft.block.BlockLeaves p0) {
        super(p0);
        func_77656_e(0);
        func_77627_a(true);
    }
    protected ItemLeaves() {}
    /** getMetadata, as 1.12.2: placed leaves never decay (bit 4 set) */
    @Override public int func_77647_b(int damage) { return damage | 4; }
}
