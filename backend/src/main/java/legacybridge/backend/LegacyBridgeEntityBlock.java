package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A bridge block whose legacy block has a tile entity (D16): its block entity carries the legacy one. */
public class LegacyBridgeEntityBlock extends LegacyBridgeBlock implements EntityBlock {
    LegacyBridgeEntityBlock(Properties properties, legacybridge.v1122.net.minecraft.block.Block legacy) {
        super(properties, legacy);
    }

    /** Block events (addBlockEvent) go to the tile entity's receiveClientEvent, as vanilla's chests do. */
    @Override
    protected boolean triggerEvent(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int id, int param) {
        var be = level.getBlockEntity(pos);
        return be != null && be.triggerEvent(id, param);
    }

    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getOcclusionShape(BlockState state) {
        return state.getValue(OCCLUDES) ? super.getOcclusionShape(state) : net.minecraft.world.phys.shapes.Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) { return !state.getValue(OCCLUDES) || super.propagatesSkylightDown(state); }

    /** No corner shading from a block that isn't a full cube (the modern game would shade by its collision box). */
    @Override
    protected float getShadeBrightness(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return state.getValue(OCCLUDES) ? super.getShadeBrightness(state, level, pos) : 1F;
    }

    /** Asks the legacy block, as 1.12.2 did per position: true if it hides every neighbour's face (false on any doubt about a side). */
    boolean legacyOccludes(net.minecraft.world.level.Level level, BlockPos pos, BlockState state) {
        try {
            var world = LegacyWorlds.get(level);
            var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
            var actual = legacy().func_176221_a(legacyState(state), world, lpos);
            for (var side : legacybridge.v1122.net.minecraft.util.EnumFacing.values()) if (!legacy().doesSideBlockRendering(actual, world, lpos, side)) return false;
            return true;
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy doesSideBlockRendering at {} failed", pos, e);
            return state.getValue(OCCLUDES);
        }
    }

    /** Right-click opens the legacy tile entity's window, if it has one (D17). Sneak-click still places against it. */
    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
        if (!(player instanceof net.minecraft.server.level.ServerPlayer sp)) return net.minecraft.world.InteractionResult.SUCCESS; // the server decides
        return LegacyMenus.open(sp, pos, hit.getDirection(), hit.getLocation()) ? net.minecraft.world.InteractionResult.SUCCESS_SERVER : net.minecraft.world.InteractionResult.PASS;
    }

    /**
     * Drops come from the legacy block (1.12.2 getDrops), with its tile entity still visible to it, so IC2 drops
     * the right cable or a machine with its contents. Without a legacy tile entity: the generated loot table.
     */
    @Override
    protected java.util.List<net.minecraft.world.item.ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        var be = params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        if (!(be instanceof LegacyBridgeBlockEntity lbe) || lbe.legacyOrRemoved() == null || !(params.getLevel() instanceof net.minecraft.server.level.ServerLevel level))
            return lootTableDrops(state, params); // no legacy tile entity to ask
        BlockPos pos = lbe.getBlockPos();
        var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
        var ls = legacyState(state);
        NeoForgeWorldAccess.BREAKING.set(lbe);
        try {
            java.util.List<net.minecraft.world.item.ItemStack> out = new java.util.ArrayList<>();
            for (Object o : legacy().getDrops(LegacyWorlds.get(level), lpos, ls, 0)) {
                var m = LegacyStacks.toModern((legacybridge.v1122.net.minecraft.item.ItemStack) o);
                if (!m.isEmpty()) out.add(m);
            }
            return out;
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.error("legacy drops at {} failed; using the loot table", pos, e);
            return lootTableDrops(state, params);
        } finally {
            NeoForgeWorldAccess.BREAKING.remove();
        }
    }

    /** A cable joins towards each neighbour that is a legacy tile entity block (a machine or another cable). */
    @Override
    protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos,
            net.minecraft.core.Direction dir, BlockPos neighbourPos, BlockState neighbourState, net.minecraft.util.RandomSource random) {
        if (!isCable(state)) return state;
        return state.setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(dir), neighbourState.getBlock() instanceof LegacyBridgeEntityBlock);
    }

    boolean isCable(BlockState state) { return connects() && state.getValue(meta()) == LegacyClientAssets.IC2_CABLE; }

    /**
     * The state with every side's join worked out (a cable just placed). shortcut: joins towards any legacy
     * tile entity block, whether or not IC2 would connect there; ask IC2's cable connectivity when that matters.
     */
    BlockState withJoins(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        if (!isCable(state)) return state;
        for (var e : net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.entrySet())
            state = state.setValue(e.getValue(), level.getBlockState(pos.relative(e.getKey())).getBlock() instanceof LegacyBridgeEntityBlock);
        return state;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LegacyBridgeBlockEntity(pos, state);
    }
}
