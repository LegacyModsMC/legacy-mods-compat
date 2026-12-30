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
        if (!(player instanceof net.minecraft.server.level.ServerPlayer sp)) {
            if (level.isClientSide() && activates()) LegacyPlayerTick.Client.activate(player, this, state, pos, hit);
            return net.minecraft.world.InteractionResult.SUCCESS; // the server decides
        }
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

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LegacyBridgeBlockEntity(pos, state);
    }
}
