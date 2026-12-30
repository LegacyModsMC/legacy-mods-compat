package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Modern block entity holding one legacy 1.12.2 tile entity (D16). The legacy world (BridgedWorld)
 * ticks it; this stores it, saves it with the chunk (the legacy tile entity's own NBT under "legacy")
 * and, when the chunk loads, rebuilds it the 1.12.2 way and puts it back into the legacy world.
 */
public final class LegacyBridgeBlockEntity extends BlockEntity {
    static BlockEntityType<LegacyBridgeBlockEntity> TYPE;

    private legacybridge.v1122.net.minecraft.tileentity.TileEntity legacy;
    private CompoundTag pending; // loaded legacy NBT, waiting for the level
    private CompoundTag lastGood; // what this tile entity last loaded or saved, for when its own save fails

    public LegacyBridgeBlockEntity(BlockPos pos, BlockState state) {
        super(TYPE, pos, state);
    }

    public legacybridge.v1122.net.minecraft.tileentity.TileEntity legacy() { return legacy; }

    /**
     * Client (D20): the look its 1.12.2 actual state draws with ("model|x|y", LegacyModelFixes.lookOf), asked while
     * the chunk is drawn, as 1.12.2 did: the mod's getActualState reads its tile entity (IC2: facing, on/off).
     */
    String look() {
        if (level == null || !level.isClientSide() || legacy == null || !(getBlockState().getBlock() instanceof LegacyBridgeBlock b)) return null;
        try {
            var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
            var actual = b.legacy().func_176221_a(b.legacyState(getBlockState()), LegacyWorlds.get(level), lpos);
            String l = LegacyModelFixes.lookOf(b.legacy(), actual);
            return l;
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy look at {} failed", worldPosition, e);
            return null;
        }
    }

    /** Client (D20): the 1.12.2 state a mod's own model draws from: the actual state plus the mod's extra (unlisted) properties. Null when there is none. */
    legacybridge.v1122.net.minecraft.block.state.IBlockState drawState() {
        if (level == null || legacy == null || !(getBlockState().getBlock() instanceof LegacyBridgeBlock b)) return null;
        var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
        var world = LegacyWorlds.get(level);
        return b.legacy().getExtendedState(b.legacy().func_176221_a(b.legacyState(getBlockState()), world, lpos), world, lpos);
    }

    private void makeLegacy() {
        if (isRemoved() || legacy != null || pending != null || !(level instanceof ServerLevel sl) || level.getBlockEntity(worldPosition) != this || !(getBlockState().getBlock() instanceof LegacyBridgeBlock b)) return;
        var w = LegacyWorlds.get(sl);
        var lp = new legacybridge.v1122.net.minecraft.util.math.BlockPos(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
        if (w.func_175625_s(lp) != null) return;
        try {
            var made = b.legacy().createTileEntity(w, b.legacyState(getBlockState()));
            if (made != null) w.func_175690_a(lp, made);
        } catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("legacy tile entity of {} at {} failed", b.legacy().getRegistryName(), worldPosition, e); }
    }

    /** The tile entity a mod's own breakBlock took away (EnderStorage calls removeTileEntity there): 1.12.2 asked for drops before breakBlock, we do after. */
    private legacybridge.v1122.net.minecraft.tileentity.TileEntity removedLegacy;
    legacybridge.v1122.net.minecraft.tileentity.TileEntity legacyOrRemoved() { return legacy != null ? legacy : removedLegacy; }

    void setLegacy(legacybridge.v1122.net.minecraft.tileentity.TileEntity te) {
        if (te == null && legacy != null) removedLegacy = legacy;
        if (te != legacy) lastGood = null;
        legacy = te;
        setChanged();
        if (te != null && level != null) LegacyBridgeBlock.refreshLight(level, worldPosition);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        CompoundTag tag = pending;
        if (legacy != null) {
            try {
                tag = lastGood = (CompoundTag) LegacyNbt.toModern(legacy.func_189515_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()));
            } catch (RuntimeException | LinkageError e) { // keep the last good data rather than lose the machine
                tag = lastGood;
                LegacyBridgeMod.LOG.error("couldn't save legacy tile entity {} at {}; keeping its previous data", legacy, worldPosition, e);
            }
        }
        if (tag != null) out.store("legacy", CompoundTag.CODEC, tag);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        pending = in.read("legacy", CompoundTag.CODEC).orElse(null);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide() && legacy == null) { // a tile entity the mod installed before this block entity existed
            legacy = takePending(level, worldPosition);
            if (legacy != null) LegacyWorlds.get(level).func_184138_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()), null, null, 3); // redraw
            return;
        }
        if (legacy == null && pending == null && level instanceof ServerLevel sl0 && getBlockState().getBlock() instanceof LegacyBridgeBlock) {
            // a block put there by plain setBlock (a command, another mod): 1.12.2's chunk made its tile entity, so do the same.
            // Next tick, once the chunk has registered this block entity (the legacy world's own setBlockState makes its tile entity at once, and this finds it).
            sl0.getServer().execute(this::makeLegacy);
            return;
        }
        wake();
    }

    String state() { return "legacy " + legacy + ", saved data " + (pending == null ? "none" : "waiting") + ", waking " + waking + " (" + wakes + " deep)"; } // for tests
    private boolean waking; // or it failed to: asked once only
    private static int wakes; // server thread only
    /**
     * Server: the saved tile entity comes to life; also as soon as other code asks for it ({@link NeoForgeWorldAccess#tileEntity}). 1.12.2's chunks load
     * with their tile entities; today's onLoad comes ticks later, and a mod asking for a neighbour in between was told there is none.
     */
    legacybridge.v1122.net.minecraft.tileentity.TileEntity wake() {
        // shortcut: a line of pipes that each look at the next while loading wakes 32 deep, the rest at their own onLoad
        if (pending == null || legacy != null || waking || wakes >= 32 || !(level instanceof ServerLevel sl)) return legacy;
        waking = true; // its own reading may ask for this very spot
        wakes++;
        try { wake(sl); } finally { wakes--; waking = legacy == null; }
        return legacy;
    }
    private void wake(ServerLevel sl) {
        var world = LegacyWorlds.get(sl);
        var te = legacybridge.v1122.net.minecraft.tileentity.TileEntity.func_190200_a(world, (legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) LegacyNbt.toLegacy(pending));
        if (te == null) return; // logged; the data stays in `pending` and is saved again, so nothing is lost
        legacy = te;
        lastGood = pending;
        pending = null;
        world.func_175690_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()), te);
    }

    // ---- client copy (D20): the mod's own 1.12.2 update data (getUpdateTag) reaches the client, where a copy of
    // its tile entity lives in the client's legacy world for the mod's drawing code to read.

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (legacy != null) {
            try { tag.put("legacy", LegacyNbt.toModern(legacy.func_189517_E_())); }
            catch (RuntimeException e) { LegacyBridgeMod.LOG.debug("legacy update tag of {} at {} failed", legacy, worldPosition, e); }
        }
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this, (be, registries) -> {
            CompoundTag tag = be.getUpdateTag(registries);
            if (legacy != null) try { // the mod's own 1.12.2 packet (getUpdatePacket), for its onDataPacket on the client
                var pkt = legacy.func_189518_D_();
                if (pkt != null && pkt.func_148857_g() != null) tag.put("legacyPacket", LegacyNbt.toModern(pkt.func_148857_g()));
            } catch (RuntimeException e) { LegacyBridgeMod.LOG.debug("legacy update packet of {} at {} failed", legacy, worldPosition, e); }
            return tag;
        });
    }

    @Override public void handleUpdateTag(ValueInput in) { in.read("legacy", CompoundTag.CODEC).ifPresent(t -> clientUpdate(t)); }
    // a later update on an existing tile is a 1.12.2 data packet: its onDataPacket (Portal Gun clears its portals there and re-reads them
    // with their pair; handleUpdateTag kept the old unpaired ones). A mod with no 1.12.2 packet sent nothing: its client keeps what it has.
    private static final java.util.Set<String> PACKET_FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    @Override public void onDataPacket(net.minecraft.network.Connection net, ValueInput in) {
        if (legacy == null) in.read("legacy", CompoundTag.CODEC).ifPresent(this::clientUpdate); // the block is new here: makes the tile entity
        var packet = in.read("legacyPacket", CompoundTag.CODEC);
        if (packet.isPresent() && legacy != null && level != null && level.isClientSide()) {
            try { legacy.onDataPacket(null, new legacybridge.v1122.net.minecraft.network.play.server.SPacketUpdateTileEntity(legacy.func_174877_v(), 0, (legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) LegacyNbt.toLegacy(packet.get()))); }
            catch (RuntimeException | LinkageError e) { if (PACKET_FAILED.add(legacy.getClass().getName())) LegacyBridgeMod.LOG.warn("legacy onDataPacket of {} failed (logged once per class)", legacy.getClass().getName(), e); }
            redrawLater(level, worldPosition);
        }
    }

    // client: redraws after the mod has filled in a tile entity it installed (LegacyNetwork.Client.tick)
    private static final java.util.Set<net.minecraft.core.BlockPos> REDRAW = new java.util.HashSet<>();
    static synchronized void redrawLater(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) { REDRAW.add(pos.immutable()); }
    static void redrawNow(net.minecraft.world.level.Level level) {
        java.util.List<net.minecraft.core.BlockPos> todo;
        synchronized (LegacyBridgeBlockEntity.class) { if (REDRAW.isEmpty()) return; todo = new java.util.ArrayList<>(REDRAW); REDRAW.clear(); }
        for (var p : todo) { var s = level.getBlockState(p); level.sendBlockUpdated(p, s, s, 3); LegacyBridgeBlock.refreshLight(level, p); }
    }

    // client: tile entities the mod installed where no block entity was yet (see NeoForgeWorldAccess.setTileEntity)
    private static final java.util.Map<net.minecraft.world.level.Level, java.util.Map<net.minecraft.core.BlockPos, legacybridge.v1122.net.minecraft.tileentity.TileEntity>> PENDING = new java.util.WeakHashMap<>();
    static synchronized void hold(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, legacybridge.v1122.net.minecraft.tileentity.TileEntity te) {
        PENDING.computeIfAbsent(level, l -> new java.util.HashMap<>()).put(pos.immutable(), te);
    }
    static synchronized void unloaded(net.minecraft.world.level.Level level) { PENDING.remove(level); } // the tile entities hold their world
    static synchronized legacybridge.v1122.net.minecraft.tileentity.TileEntity pendingAt(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        var m = PENDING.get(level);
        return m == null ? null : m.get(pos);
    }
    private static synchronized legacybridge.v1122.net.minecraft.tileentity.TileEntity takePending(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        var m = PENDING.get(level);
        return m == null ? null : m.remove(pos);
    }

    /** 1.12.2 client: the first update makes the tile entity, later ones go to handleUpdateTag. */
    private void clientUpdate(CompoundTag tag) {
        if (level == null || !level.isClientSide()) return;
        var nbt = (legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) LegacyNbt.toLegacy(tag);
        try {
            if (legacy == null) legacy = takePending(level, worldPosition);
            if (legacy == null) {
                var world = LegacyWorlds.get(level);
                // the block makes it, as in the 1.12.2 client's chunk (IC2's and ForgeMultipart's make none: their own packets bring it)
                if (getBlockState().getBlock() instanceof LegacyBridgeBlock b) legacy = b.legacy().createTileEntity(world, b.legacyState(getBlockState()));
                if (legacy == null) return;
                legacy.func_145834_a(world); // setWorld
                legacy.func_174878_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ())); // setPos
                world.legacyBridgeAddClientTile(legacy); // ticks on the client, as 1.12.2 (BuildCraft's quarry moves its drill there)
            }
            if (!nbt.func_82582_d()) legacy.handleUpdateTag(nbt);
            redrawLater(level, worldPosition); // the look may depend on what just arrived (Energy Converters: the first frame drew with no data)
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy client update at {} failed", worldPosition, e);
        }
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        return legacy != null && legacy.func_145842_c(id, param); // receiveClientEvent (chest lid count)
    }

    /**
     * 1.12.2 breakBlock for a tile entity block, while its tile entity is still there (BuildCraft's markers drop out of their
     * cache here and tell the clients: without it a Land Mark volume taken by a quarry kept its lasers).
     */
    @Override
    public void preRemoveSideEffects(net.minecraft.core.BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (!(level instanceof ServerLevel sl) || !(state.getBlock() instanceof LegacyBridgeBlock b)) return;
        try {
            b.legacy().func_180663_b(LegacyWorlds.get(sl), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), b.legacyState(state));
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy breakBlock of {} at {} failed", b.legacy(), pos, e);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (legacy != null && level instanceof ServerLevel sl) { // block gone vs chunk unloaded; asking the level for the block would load a chunk on its way out again
            var chunk = sl.getChunkSource().getChunkNow(worldPosition.getX() >> 4, worldPosition.getZ() >> 4);
            LegacyWorlds.removed(sl, legacy, chunk == null || chunk.getBlockState(worldPosition).getBlock() == getBlockState().getBlock());
        }
        else if (legacy != null && level != null && level.isClientSide()) LegacyWorlds.removedOnClient(level, legacy);
    }
}
