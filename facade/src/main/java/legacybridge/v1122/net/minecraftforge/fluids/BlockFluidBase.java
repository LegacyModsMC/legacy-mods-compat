// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class BlockFluidBase extends legacybridge.v1122.net.minecraft.block.Block implements IFluidBlock {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyInteger LEVEL = legacybridge.v1122.net.minecraft.block.properties.PropertyInteger.func_177719_a("level", 0, 15);

    /** Blocks a fluid doesn't wash away (Forge 1.12.2's list; false = not displaceable). */
    protected static final java.util.Map<legacybridge.v1122.net.minecraft.block.Block, Boolean> defaultDisplacements = new java.util.HashMap<>();
    static {
        for (String n : new String[]{"wooden_door", "spruce_door", "birch_door", "jungle_door", "acacia_door", "dark_oak_door", "trapdoor", "iron_trapdoor",
                "fence", "spruce_fence", "birch_fence", "jungle_fence", "dark_oak_fence", "acacia_fence", "nether_brick_fence",
                "fence_gate", "spruce_fence_gate", "birch_fence_gate", "jungle_fence_gate", "dark_oak_fence_gate", "acacia_fence_gate",
                "wooden_pressure_plate", "stone_pressure_plate", "light_weighted_pressure_plate", "heavy_weighted_pressure_plate",
                "ladder", "iron_bars", "glass_pane", "stained_glass_pane", "portal", "end_portal", "cobblestone_wall", "barrier",
                "standing_banner", "wall_banner", "cake", "iron_door", "standing_sign", "wall_sign", "reeds"})
            defaultDisplacements.put((legacybridge.v1122.net.minecraft.block.Block) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS
                    .getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", n)), false);
    }

    public java.util.Map displacements = new java.util.HashMap<>();
    protected int quantaPerBlock = 8;
    protected float quantaPerBlockFloat = 8F;
    public int density = 1;
    protected int densityDir = -1;
    protected int temperature = 295;
    protected int tickRate = 20;
    protected int maxScaledLight = 0;
    protected final String fluidName;
    protected final Fluid definedFluid;

    public BlockFluidBase(Fluid fluid, legacybridge.v1122.net.minecraft.block.material.Material material, legacybridge.v1122.net.minecraft.block.material.MapColor mapColor) {
        super(material, mapColor);
        func_149675_a(true); // ticks randomly
        func_149649_H();     // disableStats
        this.fluidName = fluid.getName();
        this.density = fluid.density;
        this.temperature = fluid.temperature;
        this.maxScaledLight = fluid.luminosity;
        this.tickRate = fluid.viscosity / 200;
        this.densityDir = fluid.density > 0 ? -1 : 1;
        fluid.setBlock(this);
        this.definedFluid = fluid;
        displacements.putAll(defaultDisplacements);
        func_180632_j(func_176194_O().func_177621_b().func_177226_a(LEVEL, getMaxRenderHeightMeta()));
    }
    public BlockFluidBase(Fluid fluid, legacybridge.v1122.net.minecraft.block.material.Material material) { this(fluid, material, material.func_151565_r()); }

    public abstract int getMaxRenderHeightMeta();

    // shortcut: plain state container (Forge used an ExtendedBlockState with unlisted render properties); add them for client rendering.
    @Override protected legacybridge.v1122.net.minecraft.block.state.BlockStateContainer func_180661_e() { return new legacybridge.v1122.net.minecraft.block.state.BlockStateContainer(this, new legacybridge.v1122.net.minecraft.block.properties.IProperty[]{LEVEL}); }
    @Override public int func_176201_c(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return (Integer) state.func_177229_b(LEVEL); }
    @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState func_176203_a(int meta) { return func_176223_P().func_177226_a(LEVEL, meta); }

    public Fluid getFluid() { return FluidRegistry.getFluid(fluidName); }
    // ---- Forge 1.12.2 BlockFluidBase behaviour: a fluid isn't an opaque cube, has no collision box and keeps itself ticking
    private static final legacybridge.v1122.net.minecraft.block.material.Material PORTAL = legacybridge.v1122.net.minecraft.block.material.Material.field_151567_E;
    @Override public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; }
    @Override public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_180646_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return null; }
    @Override public boolean func_176209_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, boolean fullHit) { return fullHit && (Integer) state.func_177229_b(LEVEL) == 0; }
    @Override public void func_176213_c(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state) { world.func_175684_a(pos, this, tickRate); }
    @Override public void func_189540_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.Block block, legacybridge.v1122.net.minecraft.util.math.BlockPos from) { world.func_175684_a(pos, this, tickRate); }

    /** The density of the fluid block at pos; MAX_VALUE for anything else (vanilla water and lava included, so they get displaced). */
    public static int getDensity(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        return world.func_180495_p(pos).func_177230_c() instanceof BlockFluidBase f ? f.density : Integer.MAX_VALUE;
    }

    public boolean canDisplace(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        if (world.func_175623_d(pos)) return true;
        var state = world.func_180495_p(pos);
        var block = state.func_177230_c();
        if (block == this) return false;
        if (displacements.containsKey(block)) return (Boolean) displacements.get(block);
        var material = state.func_185904_a();
        if (material.func_76230_c() || material == PORTAL) return false;
        int d = getDensity(world, pos);
        return d == Integer.MAX_VALUE || density > d;
    }

    public boolean displaceIfPossible(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        if (!canDisplace(world, pos)) return false;
        var state = world.func_180495_p(pos);
        if (!world.func_175623_d(pos) && (displacements.containsKey(state.func_177230_c()) || getDensity(world, pos) == Integer.MAX_VALUE)) state.func_177230_c().func_176226_b(world, pos, state, 0);
        return true;
    }

    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.BlockRenderLayer renderLayer;
    /** Forge: 1..16, else 8 */
    public BlockFluidBase setQuantaPerBlock(int quanta) {
        if (quanta > 16 || quanta < 1) quanta = 8;
        quantaPerBlock = quanta;
        quantaPerBlockFloat = quanta;
        return this;
    }
    /** how full the block is, 0 to 1 */
    public float getQuantaPercentage(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        var state = p0.func_180495_p(p1);
        return state.func_177230_c() != this ? 0F : (quantaPerBlock - (Integer) state.func_177229_b(LEVEL)) / quantaPerBlockFloat;
    }
    /** getFilledPercentage: negative for a gas, which fills from the top */
    @Override public float getFilledPercentage(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return Math.min(1F, getQuantaPercentage(world, pos)) * (density > 0 ? 1 : -1); }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.math.Vec3d getFogColor(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, legacybridge.v1122.net.minecraft.entity.Entity p3, legacybridge.v1122.net.minecraft.util.math.Vec3d p4, float p5) {
        legacybridge.facade.Stub.hit("BlockFluidBase.getFogColor(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;F)Lnet/minecraft/util/math/Vec3d;");
        return null;
    }
}
