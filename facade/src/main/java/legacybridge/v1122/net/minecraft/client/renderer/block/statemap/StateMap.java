package legacybridge.v1122.net.minecraft.client.renderer.block.statemap;

/** 1.12.2's configurable mapper: a property can name the model (plus a suffix), others can be left out of the variant. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class StateMap extends StateMapperBase {
    private final legacybridge.v1122.net.minecraft.block.properties.IProperty field_178142_a; // name
    private final String field_178141_c; // suffix
    private final java.util.List<legacybridge.v1122.net.minecraft.block.properties.IProperty> field_178140_d; // ignored

    private StateMap(legacybridge.v1122.net.minecraft.block.properties.IProperty name, String suffix, java.util.List<legacybridge.v1122.net.minecraft.block.properties.IProperty> ignored) {
        field_178142_a = name; field_178141_c = suffix; field_178140_d = ignored;
    }

    @Override protected legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation func_178132_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        java.util.Map values = new java.util.LinkedHashMap(state.func_177228_b());
        String location;
        if (field_178142_a == null) location = state.func_177230_c().getRegistryName().toString();
        else location = new legacybridge.v1122.net.minecraft.util.ResourceLocation(state.func_177230_c().getRegistryName().func_110624_b(), field_178142_a.func_177702_a((Comparable) values.remove(field_178142_a)) + (field_178141_c == null ? "" : field_178141_c)).toString();
        for (var p : field_178140_d) values.remove(p);
        return new legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation(location, func_178131_a(values));
    }

    public static class Builder {
        private legacybridge.v1122.net.minecraft.block.properties.IProperty name;
        private String suffix;
        private final java.util.List<legacybridge.v1122.net.minecraft.block.properties.IProperty> ignored = new java.util.ArrayList<>();

        public Builder() {}
        /** withName */
        public Builder func_178440_a(legacybridge.v1122.net.minecraft.block.properties.IProperty p) { name = p; return this; }
        /** withSuffix */
        public Builder func_178439_a(String s) { suffix = s; return this; }
        /** ignore */
        public Builder func_178442_a(legacybridge.v1122.net.minecraft.block.properties.IProperty[] ps) { ignored.addAll(java.util.List.of(ps)); return this; }
        /** build */
        public StateMap func_178441_a() { return new StateMap(name, suffix, ignored); }
    }
}
