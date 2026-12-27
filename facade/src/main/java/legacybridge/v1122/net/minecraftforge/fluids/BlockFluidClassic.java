// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockFluidClassic extends legacybridge.v1122.net.minecraftforge.fluids.BlockFluidBase {
    protected FluidStack stack;
    public BlockFluidClassic(Fluid fluid, legacybridge.v1122.net.minecraft.block.material.Material material, legacybridge.v1122.net.minecraft.block.material.MapColor mapColor) {
        super(fluid, material, mapColor);
        stack = new FluidStack(fluid, 1000); // Fluid.BUCKET_VOLUME
    }
    public BlockFluidClassic(Fluid fluid, legacybridge.v1122.net.minecraft.block.material.Material material) { this(fluid, material, material.func_151565_r()); }
    @Override public int getMaxRenderHeightMeta() { return 0; }
    /** isSourceBlock: a full block of this fluid */
    public boolean isSourceBlock(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        var state = world.func_180495_p(pos);
        return state.func_177230_c() == this && ((Integer) state.func_177229_b(LEVEL)) == 0;
    }

    // ---- Forge 1.12.2 BlockFluidClassic flow (updateTick): decay from the neighbours, then flow down, then sideways by the cheapest way
    protected boolean[] isOptimalFlowDirection = new boolean[4];
    protected int[] flowCost = new int[4];
    private static final int[][] SIDES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    public int getQuantaValue(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        if (world.func_175623_d(pos)) return 0;
        var state = world.func_180495_p(pos);
        return state.func_177230_c() != this ? -1 : quantaPerBlock - (Integer) state.func_177229_b(LEVEL);
    }

    @Override public void func_180650_b(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state, java.util.Random rand) {
        int quantaRemaining = quantaPerBlock - (Integer) state.func_177229_b(LEVEL);
        if (quantaRemaining < quantaPerBlock) { // not a source: its level follows the fluid above or beside it
            int expQuanta;
            var up = pos.func_177982_a(0, -densityDir, 0);
            if (world.func_180495_p(up).func_177230_c() == this) expQuanta = quantaPerBlock - 1;
            else {
                int max = -100;
                for (var s : SIDES) { int q = getQuantaValue(world, pos.func_177982_a(s[0], 0, s[1])); if (q > 0 && q > max) max = q; }
                expQuanta = max - 1;
            }
            if (expQuanta != quantaRemaining) {
                quantaRemaining = expQuanta;
                if (expQuanta <= 0) world.func_175656_a(pos, legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P());
                else {
                    world.func_180501_a(pos, state.func_177226_a(LEVEL, quantaPerBlock - expQuanta), 2);
                    world.func_175684_a(pos, this, tickRate);
                    world.func_175685_c(pos, this, true);
                }
            }
        }
        var below = pos.func_177982_a(0, densityDir, 0);
        if (canDisplace(world, below)) { flowIntoBlock(world, below, 1); return; }
        int flowMeta = quantaPerBlock - quantaRemaining + 1;
        if (flowMeta >= quantaPerBlock) return;
        if (isSourceBlock(world, pos) || !isFlowingVertically(world, pos)) {
            if (world.func_180495_p(pos.func_177982_a(0, -densityDir, 0)).func_177230_c() == this) flowMeta = 1;
            boolean[] flowTo = getOptimalFlowDirections(world, pos);
            for (int i = 0; i < 4; i++) if (flowTo[i]) flowIntoBlock(world, pos.func_177982_a(SIDES[i][0], 0, SIDES[i][1]), flowMeta);
        }
    }

    protected void flowIntoBlock(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, int meta) {
        if (meta >= 0 && displaceIfPossible(world, pos)) world.func_180501_a(pos, func_176223_P().func_177226_a(LEVEL, meta), 3);
    }

    protected boolean canFlowInto(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        if (world.func_175623_d(pos)) return true;
        var state = world.func_180495_p(pos);
        var block = state.func_177230_c();
        if (block == this) return true;
        if (displacements.containsKey(block)) return (Boolean) displacements.get(block);
        var m = state.func_185904_a();
        if (m.func_76230_c() || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151586_h || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151587_i
                || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151567_E) return false;
        int d = getDensity(world, pos);
        return d == Integer.MAX_VALUE || density > d;
    }

    public boolean isFlowingVertically(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        var above = pos.func_177982_a(0, -densityDir, 0);
        return world.func_180495_p(above).func_177230_c() == this || world.func_180495_p(pos).func_177230_c() == this && canFlowInto(world, pos.func_177982_a(0, densityDir, 0));
    }

    protected boolean[] getOptimalFlowDirections(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        for (int side = 0; side < 4; side++) {
            flowCost[side] = 1000;
            var p = pos.func_177982_a(SIDES[side][0], 0, SIDES[side][1]);
            if (!canFlowInto(world, p) || isSourceBlock(world, p)) continue;
            flowCost[side] = canFlowInto(world, p.func_177982_a(0, densityDir, 0)) ? 0 : calculateFlowCost(world, p, 1, side);
        }
        int min = Math.min(Math.min(flowCost[0], flowCost[1]), Math.min(flowCost[2], flowCost[3]));
        for (int side = 0; side < 4; side++) isOptimalFlowDirection[side] = flowCost[side] == min;
        return isOptimalFlowDirection;
    }

    protected int calculateFlowCost(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, int recurseDepth, int side) {
        int cost = 1000;
        for (int adj = 0; adj < 4; adj++) {
            if (adj == (side ^ 1)) continue; // not back where it came from
            var p = pos.func_177982_a(SIDES[adj][0], 0, SIDES[adj][1]);
            if (!canFlowInto(world, p) || isSourceBlock(world, p)) continue;
            if (canFlowInto(world, p.func_177982_a(0, densityDir, 0))) return recurseDepth;
            if (recurseDepth >= 4) continue;
            cost = Math.min(cost, calculateFlowCost(world, p, recurseDepth + 1, adj));
        }
        return cost;
    }
    /** drain: a source block gives a bucket and is gone */
    @Override public FluidStack drain(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, boolean doDrain) {
        if (!isSourceBlock(world, pos)) return null;
        if (doDrain) world.func_175698_g(pos);
        return stack.copy();
    }
}
