package legacybridge.v1122.net.minecraft.client.renderer.block.statemap;

/** 1.12.2's state mapper base (D20): every valid state of a block -> its model location; the variant is "prop=value,..." sorted by name. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class StateMapperBase implements IStateMapper {
    protected java.util.Map<legacybridge.v1122.net.minecraft.block.state.IBlockState, legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation> field_178133_b = new java.util.LinkedHashMap<>(); // mapStateModelLocations

    protected StateMapperBase() {}

    /** getPropertyString */
    public String func_178131_a(java.util.Map values) {
        StringBuilder sb = new StringBuilder();
        java.util.List<java.util.Map.Entry> entries = new java.util.ArrayList<>(values.entrySet());
        entries.sort(java.util.Comparator.comparing(e -> ((legacybridge.v1122.net.minecraft.block.properties.IProperty) e.getKey()).func_177701_a()));
        for (java.util.Map.Entry e : entries) {
            legacybridge.v1122.net.minecraft.block.properties.IProperty p = (legacybridge.v1122.net.minecraft.block.properties.IProperty) e.getKey();
            if (sb.length() > 0) sb.append(',');
            sb.append(p.func_177701_a()).append('=').append(p.func_177702_a((Comparable) e.getValue()));
        }
        return sb.length() == 0 ? "normal" : sb.toString();
    }

    /** putStateModelLocations */
    @Override public java.util.Map func_178130_a(legacybridge.v1122.net.minecraft.block.Block block) {
        for (Object s : block.func_176194_O().func_177619_a()) field_178133_b.put((legacybridge.v1122.net.minecraft.block.state.IBlockState) s, func_178132_a((legacybridge.v1122.net.minecraft.block.state.IBlockState) s));
        return field_178133_b;
    }

    /** One state's location, asked directly (some mods' states don't work as map keys: IC2's compare equal across types). */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation legacyBridgeLocation(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return func_178132_a(state); }

    /** getModelResourceLocation */
    protected abstract legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation func_178132_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state);
}
