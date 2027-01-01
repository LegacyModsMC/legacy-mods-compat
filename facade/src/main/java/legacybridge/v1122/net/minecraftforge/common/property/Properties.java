package legacybridge.v1122.net.minecraftforge.common.property;

import legacybridge.v1122.net.minecraftforge.common.model.IModelState;

public class Properties {
    protected Properties() {}

    public static class PropertyAdapter implements IUnlistedProperty {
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
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyBool StaticProperty = legacybridge.v1122.net.minecraft.block.properties.PropertyBool.func_177716_a("static"); // false: the block entity renderer draws the moving parts
    public static IUnlistedProperty AnimationProperty = new IUnlistedProperty<IModelState>() {
        public String getName() { return "forge_animation"; }
        public boolean isValid(IModelState state) { return true; }
        public Class<IModelState> getType() { return IModelState.class; }
        public String valueToString(IModelState state) { return state.toString(); }
    };
}
