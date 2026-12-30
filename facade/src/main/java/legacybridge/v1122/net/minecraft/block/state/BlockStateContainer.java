// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.block.state;

import com.google.common.collect.*;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Every state of one block: the cartesian product of its properties' allowed values, built once.
 * Properties are ordered by name; the first state is the base state. Each state has a table
 * (property, value) -> neighbouring state, so withProperty is a lookup.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockStateContainer {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z0-9_]+$");

    private final Block block;
    private final ImmutableSortedMap<String, IProperty<?>> properties;
    private final ImmutableList<IBlockState> validStates;

    public BlockStateContainer(Block p0, IProperty[] p1) { this(p0, p1, ImmutableMap.of()); }

    /** Forge's variant with unlisted (extended) properties; those aren't modelled yet and are ignored. */
    protected BlockStateContainer(Block blockIn, IProperty<?>[] props, ImmutableMap unlistedProperties) {
        this.block = blockIn;
        Map<String, IProperty<?>> byName = new HashMap<>();
        for (IProperty<?> p : props) {
            validateProperty(blockIn, p);
            byName.put(p.func_177701_a(), p);
        }
        this.properties = ImmutableSortedMap.copyOf(byName);
        List<List<Comparable>> values = new ArrayList<>();
        for (IProperty<?> p : properties.values()) values.add(new ArrayList<>(p.func_177700_c()));
        Map<Map<IProperty, Comparable>, StateImplementation> all = new LinkedHashMap<>();
        List<StateImplementation> states = new ArrayList<>();
        for (List<Comparable> combo : Lists.cartesianProduct(values)) {
            Map<IProperty, Comparable> m = new LinkedHashMap<>();
            int i = 0;
            for (IProperty<?> p : properties.values()) m.put(p, combo.get(i++));
            StateImplementation st = createState(blockIn, ImmutableMap.copyOf(m), unlistedProperties);
            all.put(m, st);
            states.add(st);
        }
        for (StateImplementation st : states) st.buildPropertyValueTable(all);
        this.validStates = ImmutableList.copyOf(states);
    }

    /** validateProperty (MCP name func_185919_a). */
    public static String func_185919_a(Block p0, IProperty p1) { return validateProperty(p0, p1); }

    public static <T extends Comparable<T>> String validateProperty(Block block, IProperty<T> property) {
        String s = property.func_177701_a();
        if (!NAME_PATTERN.matcher(s).matches())
            throw new IllegalArgumentException("Block: " + block.getClass() + " has invalidly named property: " + s);
        for (T t : property.func_177700_c()) {
            String v = property.func_177702_a(t);
            if (!NAME_PATTERN.matcher(v).matches())
                throw new IllegalArgumentException("Block: " + block.getClass() + " has property: " + s + " with invalidly named value: " + v);
        }
        return s;
    }

    protected BlockStateContainer.StateImplementation createState(Block p0, ImmutableMap p1, ImmutableMap p2) {
        return new StateImplementation(p0, p1);
    }

    /** getValidStates */
    public ImmutableList func_177619_a() { return validStates; }
    /** getBaseState */
    public IBlockState func_177621_b() { return validStates.get(0); }
    /** getBlock */
    public Block func_177622_c() { return block; }
    /** getProperties */
    public Collection<IProperty<?>> func_177623_d() { return properties.values(); }

    public String toString() {
        return com.google.common.base.MoreObjects.toStringHelper(this).add("block", block.getRegistryName()).add("properties", properties.keySet()).toString();
    }

    protected BlockStateContainer() { block = null; properties = ImmutableSortedMap.of(); validStates = ImmutableList.of(); }

    public static class StateImplementation extends legacybridge.v1122.net.minecraft.block.state.BlockStateBase {
        private final Block block;
        private final ImmutableMap<IProperty, Comparable> properties;
        /** propertyValueTable: (property, other value) -> that neighbouring state. */
        public ImmutableTable field_177238_c;

        public StateImplementation(Block blockIn, ImmutableMap properties) { this.block = blockIn; this.properties = properties; }

        /** Forge: copy an existing table (used by extended states). */
        public StateImplementation(Block p0, ImmutableMap p1, ImmutableTable p2) { this(p0, p1); this.field_177238_c = p2; }

        public StateImplementation() { this(null, ImmutableMap.of()); }

        public Collection func_177227_a() { return Collections.unmodifiableCollection(properties.keySet()); }

        public Comparable func_177229_b(IProperty p0) {
            Comparable v = properties.get(p0);
            if (v == null) throw new IllegalArgumentException("Cannot get property " + p0 + " as it does not exist in " + block.func_176194_O());
            return (Comparable) p0.func_177699_b().cast(v);
        }

        public IBlockState func_177226_a(IProperty p0, Comparable p1) {
            Comparable current = properties.get(p0);
            if (current == null) throw new IllegalArgumentException("Cannot set property " + p0 + " as it does not exist in " + block.func_176194_O());
            // and a mod passes the enum (its own EnumFlowerType.POPPY) for them
            if (current instanceof String && p1 instanceof legacybridge.v1122.net.minecraft.util.IStringSerializable s) p1 = s.func_176610_l();
            if (current.equals(p1)) return this; // not ==: vanilla blocks' values here are strings, read from the modern state
            IBlockState s = (IBlockState) field_177238_c.get(p0, p1);
            if (s == null)
                throw new IllegalArgumentException("Cannot set property " + p0 + " to " + p1 + " on block " + block.getRegistryName() + ", it is not an allowed value");
            return s;
        }

        public ImmutableMap func_177228_b() { return properties; }
        public Block func_177230_c() { return block; }

        public boolean equals(Object o) { return this == o; }
        public int hashCode() { return properties.hashCode(); }

        /** Forge: the neighbour table. */
        public ImmutableTable getPropertyValueTable() { return field_177238_c; }
        /** buildPropertyValueTable */
        public void func_177235_a(Map<Map<IProperty, Comparable>, StateImplementation> p0) { buildPropertyValueTable(p0); }

        void buildPropertyValueTable(Map<Map<IProperty, Comparable>, StateImplementation> all) {
            if (field_177238_c != null) throw new IllegalStateException();
            Table<IProperty, Comparable, IBlockState> table = HashBasedTable.create();
            for (Map.Entry<IProperty, Comparable> e : properties.entrySet()) {
                IProperty p = e.getKey();
                for (Object o : p.func_177700_c()) {
                    Comparable c = (Comparable) o;
                    if (c == e.getValue()) continue;
                    Map<IProperty, Comparable> m = new LinkedHashMap<>(properties);
                    m.put(p, c);
                    table.put(p, c, all.get(m));
                }
            }
            field_177238_c = ImmutableTable.copyOf(table);
        }

        // ---- IBlockProperties / IBlockBehaviors: 1.12.2 forwarded these to the block
        public legacybridge.v1122.net.minecraft.block.material.Material func_185904_a() { return block.func_149688_o(this); }
        public boolean func_185917_h() { return block.func_149686_d(this); }
        public boolean func_185915_l() { return block.func_149721_r(this); }
        public boolean func_185912_n() { return block.func_149740_M(this); }
        public int func_185888_a(legacybridge.v1122.net.minecraft.world.World w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.func_180641_l(this, w, pos); }
        public int getLightOpacity(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.getLightOpacity(this, w, pos); }
        public int getLightValue(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.getLightValue(this, w, pos); }
        public int func_185889_a(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.func_185484_c(this, w, pos); }
        public int func_185906_d() { return block.func_149750_m(this); }
        public float func_185892_j() { return block.func_185485_f(this); }
        public int func_185911_a(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return block.func_180656_a(this, w, pos, side); }
        public int func_185893_b(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return block.func_176211_b(this, w, pos, side); }
        public legacybridge.v1122.net.minecraft.block.state.IBlockState func_185907_a(legacybridge.v1122.net.minecraft.util.Rotation r) { return block.func_185499_a(this, r); }
        public void func_185908_a(legacybridge.v1122.net.minecraft.world.World w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB within, java.util.List into, legacybridge.v1122.net.minecraft.entity.Entity e, boolean actual) { block.func_185477_a(this, w, pos, within, into, e, actual); }
        public boolean func_185913_b() { return block.func_149730_j(this); }
        public boolean func_185916_f() { return block.func_149710_n(this); }
        public boolean func_185897_m() { return block.func_149744_f(this); }
        public boolean isSideSolid(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return block.isSideSolid(this, w, pos, side); }
        public legacybridge.v1122.net.minecraft.util.EnumBlockRenderType func_185901_i() { return block.func_149645_b(this); }
        public boolean func_185914_p() { return block.func_149662_c(this); }
        public legacybridge.v1122.net.minecraft.block.material.MapColor func_185909_g(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.func_180659_g(this, w, pos); }
        public float func_185887_b(legacybridge.v1122.net.minecraft.world.World w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.func_176195_g(this, w, pos); }
        public float func_185903_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer pl, legacybridge.v1122.net.minecraft.world.World w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.func_180647_a(this, pl, w, pos); }
        public IBlockState func_185899_b(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.func_176221_a(this, w, pos); }
        public boolean func_185894_c(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing f) { return block.func_176225_a(this, w, pos, f); }
        public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_185900_c(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.func_185496_a(this, w, pos); }
        public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_185918_c(legacybridge.v1122.net.minecraft.world.World w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return block.func_180640_a(this, w, pos); }
        public legacybridge.v1122.net.minecraft.util.math.RayTraceResult func_185910_a(legacybridge.v1122.net.minecraft.world.World w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.math.Vec3d a, legacybridge.v1122.net.minecraft.util.math.Vec3d b) { return block.func_180636_a(this, w, pos, a, b); }
        public boolean doesSideBlockRendering(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing f) { return block.doesSideBlockRendering(this, w, pos, f); }
        public BlockFaceShape func_193401_d(legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing f) { return block.func_193383_a(w, this, pos, f); }
        public void func_189546_a(legacybridge.v1122.net.minecraft.world.World w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, Block other, legacybridge.v1122.net.minecraft.util.math.BlockPos from) { block.func_189540_a(this, w, pos, other, from); }
    }
    // ---- added by tools/stubgen --merge
    /** getProperty: by name, null if the block has none */
    public legacybridge.v1122.net.minecraft.block.properties.IProperty func_185920_a(java.lang.String name) { return properties.get(name); }
    /** Forge's BlockStateContainer.Builder: listed and unlisted properties, then build(). */
    public static class Builder {
        private final Block block;
        private final List<IProperty> listed = new ArrayList<>();
        private final List<legacybridge.v1122.net.minecraftforge.common.property.IUnlistedProperty> unlisted = new ArrayList<>();
        public Builder(Block block) { this.block = block; }
        public Builder add(IProperty... props) { listed.addAll(Arrays.asList(props)); return this; }
        public Builder add(legacybridge.v1122.net.minecraftforge.common.property.IUnlistedProperty... props) { unlisted.addAll(Arrays.asList(props)); return this; }
        public BlockStateContainer build() {
            IProperty[] l = listed.toArray(new IProperty[0]);
            if (unlisted.isEmpty()) return new BlockStateContainer(block, l);
            return new legacybridge.v1122.net.minecraftforge.common.property.ExtendedBlockState(block, l, unlisted.toArray(new legacybridge.v1122.net.minecraftforge.common.property.IUnlistedProperty[0]));
        }
    }
}
