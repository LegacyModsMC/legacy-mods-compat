package legacybridge.v1122.net.minecraftforge.common.property;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableTable;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Forge 1.12.2's block state container with unlisted properties: values a block fills in getExtendedState for drawing
 * (pipe connections, ...), which aren't part of the saved state. Each extended state remembers its clean state.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ExtendedBlockState extends legacybridge.v1122.net.minecraft.block.state.BlockStateContainer {
    private final ImmutableSet<IUnlistedProperty<?>> unlistedProperties;

    public ExtendedBlockState(Block block, IProperty[] properties, IUnlistedProperty[] unlistedProperties) {
        super(block, properties, buildUnlistedMap(unlistedProperties));
        this.unlistedProperties = ImmutableSet.copyOf(unlistedProperties);
    }
    protected ExtendedBlockState() { unlistedProperties = ImmutableSet.of(); }

    public Collection<IUnlistedProperty<?>> getUnlistedProperties() { return unlistedProperties; }

    private static ImmutableMap<IUnlistedProperty<?>, Optional<?>> buildUnlistedMap(IUnlistedProperty<?>[] unlisted) {
        ImmutableMap.Builder<IUnlistedProperty<?>, Optional<?>> b = ImmutableMap.builder();
        for (IUnlistedProperty<?> p : unlisted) b.put(p, Optional.empty());
        return b.build();
    }

    @Override
    protected StateImplementation createState(Block block, ImmutableMap properties, ImmutableMap unlisted) {
        if (unlisted == null || unlisted.isEmpty()) return super.createState(block, properties, unlisted);
        return new ExtendedStateImplementation(block, properties, unlisted, null, null);
    }

    protected static class ExtendedStateImplementation extends StateImplementation implements IExtendedBlockState {
        private final ImmutableMap<IUnlistedProperty<?>, Optional<?>> unlistedProperties;
        private IBlockState cleanState;

        protected ExtendedStateImplementation(Block block, ImmutableMap properties, ImmutableMap<IUnlistedProperty<?>, Optional<?>> unlisted, ImmutableTable table, IBlockState clean) {
            super(block, properties, table);
            this.unlistedProperties = unlisted;
            this.cleanState = clean == null ? this : clean;
        }

        /** withProperty (listed): the clean neighbour, carrying these unlisted values along if any are set */
        @Override public IBlockState func_177226_a(IProperty property, Comparable value) {
            if (func_177228_b().get(property) == value) return this;
            IBlockState clean = super.func_177226_a(property, value);
            if (clean == this.cleanState) return this;
            if (this == this.cleanState) return clean;
            return new ExtendedStateImplementation(func_177230_c(), clean.func_177228_b(), unlistedProperties, ((StateImplementation) clean).field_177238_c, clean);
        }

        @Override public IExtendedBlockState withProperty(IUnlistedProperty property, Object value) {
            if (!unlistedProperties.containsKey(property))
                throw new IllegalArgumentException("Cannot set unlisted property " + property + " as it does not exist in " + func_177230_c().func_176194_O());
            if (!property.isValid(value))
                throw new IllegalArgumentException("Cannot set unlisted property " + property + " to " + value + " on block " + func_177230_c().getRegistryName() + ", it is not an allowed value");
            Map<IUnlistedProperty<?>, Optional<?>> m = new HashMap<>(unlistedProperties);
            m.put(property, Optional.ofNullable(value));
            if (m.values().stream().noneMatch(Optional::isPresent)) return (IExtendedBlockState) cleanState; // no unlisted values: the clean state
            return new ExtendedStateImplementation(func_177230_c(), func_177228_b(), ImmutableMap.copyOf(m), field_177238_c, cleanState);
        }

        @Override public Collection<IUnlistedProperty<?>> getUnlistedNames() { return unlistedProperties.keySet(); }

        @Override public Object getValue(IUnlistedProperty property) {
            Optional<?> v = unlistedProperties.get(property);
            if (v == null) throw new IllegalArgumentException("Cannot get unlisted property " + property + " as it does not exist in " + func_177230_c().func_176194_O());
            return property.getType().cast(v.orElse(null));
        }

        @Override public ImmutableMap<IUnlistedProperty<?>, Optional<?>> getUnlistedProperties() { return unlistedProperties; }

        @Override public IBlockState getClean() { return cleanState; }
    }
}
