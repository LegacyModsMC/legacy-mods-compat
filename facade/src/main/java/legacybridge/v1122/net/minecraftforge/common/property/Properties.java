// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common.property;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Properties {
    protected Properties() {}

    public static class PropertyAdapter implements legacybridge.v1122.net.minecraftforge.common.property.IUnlistedProperty {
        public PropertyAdapter(legacybridge.v1122.net.minecraft.block.properties.IProperty p0) {
            prop = p0;
        }
        protected PropertyAdapter() {}
        private legacybridge.v1122.net.minecraft.block.properties.IProperty prop;
        public String getName() { return prop.func_177701_a(); }
        public boolean isValid(Object v) { return prop.func_177700_c().contains(v); }
        public Class getType() { return prop.func_177699_b(); }
        public String valueToString(Object v) { return prop.func_177702_a((Comparable) v); }
    }
}
