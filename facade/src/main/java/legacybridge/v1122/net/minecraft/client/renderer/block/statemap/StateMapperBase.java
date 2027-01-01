package legacybridge.v1122.net.minecraft.client.renderer.block.statemap;

import java.util.Map;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation;

/** 1.12.2's state mapper base (D20): every valid state of a block -> its model location; the variant is "prop=value,..." sorted by name. */
public abstract class StateMapperBase implements IStateMapper {
    protected Map<IBlockState, ModelResourceLocation> field_178133_b = new java.util.LinkedHashMap<>(); // mapStateModelLocations

    public StateMapperBase() {}

    /** getPropertyString */
    public String func_178131_a(Map values) {
        StringBuilder sb = new StringBuilder();
        java.util.List<Map.Entry> entries = new java.util.ArrayList<>(values.entrySet());
        entries.sort(java.util.Comparator.comparing(e -> ((IProperty) e.getKey()).func_177701_a()));
        for (Map.Entry e : entries) {
            IProperty p = (IProperty) e.getKey();
            if (sb.length() > 0) sb.append(',');
            sb.append(p.func_177701_a()).append('=').append(p.func_177702_a((Comparable) e.getValue()));
        }
        return sb.length() == 0 ? "normal" : sb.toString();
    }

    /** putStateModelLocations */
    @Override public Map func_178130_a(legacybridge.v1122.net.minecraft.block.Block block) {
        for (Object s : block.func_176194_O().func_177619_a()) field_178133_b.put((IBlockState) s, func_178132_a((IBlockState) s));
        return field_178133_b;
    }

    /** One state's location, asked directly (some mods' states don't work as map keys: IC2's compare equal across types). */
    public ModelResourceLocation legacyBridgeLocation(IBlockState state) { return func_178132_a(state); }

    /** getModelResourceLocation */
    protected abstract ModelResourceLocation func_178132_a(IBlockState state);
}
