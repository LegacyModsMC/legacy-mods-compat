// Started as a GENERATED STUB (tools/stubgen); static data hand-implemented.
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockDispenser extends legacybridge.v1122.net.minecraft.block.BlockContainer {
    /** FACING */
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176441_a =
            legacybridge.v1122.net.minecraft.block.properties.PropertyDirection.func_177714_a("facing");
    /**
     * DISPENSE_BEHAVIOR_REGISTRY: item -> behaviour, default = drop the item. Mods register here; the bridge registers each
     * entry's item with the modern dispenser, which runs the behaviour (LegacyDispense).
     */
    public static final legacybridge.v1122.net.minecraft.util.registry.RegistryDefaulted field_149943_a =
            new legacybridge.v1122.net.minecraft.util.registry.RegistryDefaulted(new legacybridge.v1122.net.minecraft.dispenser.BehaviorDefaultDispenseItem());
    /** getDispensePosition: 0.7 blocks out of the facing side, from the centre */
    public static legacybridge.v1122.net.minecraft.dispenser.IPosition func_149939_a(legacybridge.v1122.net.minecraft.dispenser.IBlockSource source) {
        var f = legacybridge.facade.world.LegacyBlockSource.facing(source);
        double x = source.func_82615_a() + 0.7 * f.func_82601_c(), y = source.func_82617_b() + 0.7 * f.func_96559_d(), z = source.func_82616_c() + 0.7 * f.func_82599_e();
        return new legacybridge.v1122.net.minecraft.dispenser.IPosition() {
            @Override public double func_82615_a() { return x; }
            @Override public double func_82617_b() { return y; }
            @Override public double func_82616_c() { return z; }
        };
    }
    protected BlockDispenser() {}
}
