package legacybridge.v1122.net.minecraftforge.common.property;

/** Forge 1.12.2's block state with unlisted properties (see ExtendedBlockState). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IExtendedBlockState extends legacybridge.v1122.net.minecraft.block.state.IBlockState {
    java.util.Collection<IUnlistedProperty<?>> getUnlistedNames();
    <V> V getValue(IUnlistedProperty<V> property);
    <V> IExtendedBlockState withProperty(IUnlistedProperty<V> property, V value);
    com.google.common.collect.ImmutableMap<IUnlistedProperty<?>, java.util.Optional<?>> getUnlistedProperties();
    legacybridge.v1122.net.minecraft.block.state.IBlockState getClean();
}
