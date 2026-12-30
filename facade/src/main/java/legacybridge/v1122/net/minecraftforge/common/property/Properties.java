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
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyBool StaticProperty = legacybridge.v1122.net.minecraft.block.properties.PropertyBool.func_177716_a("static"); // false: the block entity renderer draws the moving parts
    public static legacybridge.v1122.net.minecraftforge.common.property.IUnlistedProperty AnimationProperty = new IUnlistedProperty<legacybridge.v1122.net.minecraftforge.common.model.IModelState>() {
        public String getName() { return "forge_animation"; }
        public boolean isValid(legacybridge.v1122.net.minecraftforge.common.model.IModelState state) { return true; }
        public Class<legacybridge.v1122.net.minecraftforge.common.model.IModelState> getType() { return legacybridge.v1122.net.minecraftforge.common.model.IModelState.class; }
        public String valueToString(legacybridge.v1122.net.minecraftforge.common.model.IModelState state) { return state.toString(); }
    };
}
