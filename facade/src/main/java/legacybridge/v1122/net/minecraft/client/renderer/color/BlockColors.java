package legacybridge.v1122.net.minecraft.client.renderer.color;

/** 1.12.2's block tint handlers, registered by the mods (D20). shortcut: not yet asked by the modern renderer; drawing (D20 step 2) hooks them into modern block tinting. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockColors {
    private final java.util.Map<legacybridge.v1122.net.minecraft.block.Block, IBlockColor> handlers = new java.util.IdentityHashMap<>();

    public BlockColors() {}

    /** Whether a mod registered a handler for it (the bridge asks it from modern tinting). */
    public boolean legacyBridgeHas(legacybridge.v1122.net.minecraft.block.Block block) { return handlers.containsKey(block); }

    /** registerBlockColorHandler */
    public void func_186722_a(IBlockColor handler, legacybridge.v1122.net.minecraft.block.Block[] blocks) {
        for (var b : blocks) handlers.put(b, handler);
    }

    /** colorMultiplier: the block's handler for this tint index, -1 (no tint) without one. */
    public int func_186724_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, int tintIndex) {
        IBlockColor h = handlers.get(state.func_177230_c());
        return h == null ? -1 : h.func_186720_a(state, world, pos, tintIndex);
    }

    /** getColor (particles, maps): the handler's colour for tint 0. */
    public int func_189991_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        return func_186724_a(state, world, pos, 0);
    }
}
