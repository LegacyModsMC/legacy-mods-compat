package legacybridge.v1122.net.minecraft.client.renderer.block.statemap;

/** 1.12.2's default: the block's registry name, every property in the variant. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DefaultStateMapper extends StateMapperBase {
    public DefaultStateMapper() {}

    @Override protected legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation func_178132_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        return new legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation(state.func_177230_c().getRegistryName(), func_178131_a(state.func_177228_b()));
    }
}
