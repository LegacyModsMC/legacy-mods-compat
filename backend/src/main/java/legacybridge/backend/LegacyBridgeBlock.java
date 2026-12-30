package legacybridge.backend;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Modern block standing in for one legacy 1.12.2 block (composition model, DECISIONS P2/D12). It
 * holds the legacy object. Its "meta" state is the variant (legacy metadata) its item placed, so each
 * variant keeps its look; it has as many values as the item has variants (at least 0-15), so e.g.
 * every IC2 machine (all one legacy block, told apart by item metadata) places as itself.
 * Legacy behaviour isn't forwarded yet (K14).
 */
public class LegacyBridgeBlock extends Block implements net.minecraft.world.level.block.BonemealableBlock {
    /** Block's constructor builds the state definition before our fields are set, so the size comes in here. */
    private static final ThreadLocal<IntegerProperty> NEXT_META = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> NEXT_ENTITY = new ThreadLocal<>();
    /**
     * Tile-entity blocks: whether this one hides its neighbours' faces and blocks light. 1.12.2 asked the block per position
     * (doesSideBlockRendering: IC2's one block is a full machine here, a thin cable there); the modern game asks the state.
     */
    static final net.minecraft.world.level.block.state.properties.BooleanProperty OCCLUDES = net.minecraft.world.level.block.state.properties.BooleanProperty.create("occludes");

    private final IntegerProperty meta;
    private final legacybridge.v1122.net.minecraft.block.Block legacy;

    public static LegacyBridgeBlock create(Properties properties, legacybridge.v1122.net.minecraft.block.Block legacy, int maxMeta) {
        NEXT_META.set(IntegerProperty.create("meta", 0, maxMeta));
        boolean te;
        try { te = legacy.hasTileEntity(legacy.func_176223_P()); } catch (RuntimeException e) { te = false; }
        NEXT_ENTITY.set(te);
        var variant = NEXT_META.get();
        properties = properties.lightLevel(state -> light(legacy, state.getValue(variant)));
        try {
            return te ? new LegacyBridgeEntityBlock(properties, legacy) : new LegacyBridgeBlock(properties, legacy);
        } finally {
            NEXT_META.remove();
            NEXT_ENTITY.remove();
        }
    }

    /** The mod works this block's light out in place (IC2's luminators by their tile entity), not from its state alone. */
    private boolean ownLight;

    @Override public boolean hasDynamicLightEmission(BlockState state) { return ownLight; }

    @Override public int getLightEmission(BlockState state, net.minecraft.world.level.BlockGetter getter, net.minecraft.core.BlockPos pos) {
        if (!ownLight) return state.getLightEmission();
        var kept = getter.getAuxLightManager(pos);
        return Math.max(state.getLightEmission(), kept == null ? 0 : kept.getLightAt(pos)); // the light engine's own thread: only the kept number is safe to read
    }

    /** Asks the block for its light there and keeps the answer for the light engine; each side does this for itself. */
    static void refreshLight(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        if (!level.isLoaded(pos) || !(level.getBlockState(pos).getBlock() instanceof LegacyBridgeBlock b) || !b.ownLight) return;
        var kept = level.getAuxLightManager(pos);
        if (kept == null) return;
        int light;
        try { light = b.legacy.getLightValue(b.legacyState(level.getBlockState(pos)), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ())); }
        catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.debug("light of {} at {} failed", b, pos, e); return; }
        kept.setLightAt(pos, light);
    }

    /** onBlockClicked: the start of a left click */
    @Override
    protected void attack(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player) {
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            var lp = LegacyMenus.player(sp);
            var before = LegacyMenus.syncInventory(sp, lp); // a barrel may hand something over
            try {
                legacy.func_180649_a(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), lp);
                LegacyMenus.applyInventory(sp, lp, before, -1);
            } catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("left click on {} at {} failed", legacy.getRegistryName(), pos, e); }
            finally { LegacyMenus.close(lp, before); }
        }
    }

    /** 1.12.2 getLightValue of the variant; a block that works it out in place: see ownLight. */
    private static int light(legacybridge.v1122.net.minecraft.block.Block legacy, int variant) {
        int light;
        try { light = legacy.getLightValue(legacy.func_176203_a(variant), null, null); }
        catch (RuntimeException | LinkageError e) {
            try { light = legacy.getLightValue(null, null, null); } catch (RuntimeException | LinkageError again) { return 0; }
        }
        return Math.max(0, Math.min(15, light));
    }

    private static boolean declaresLight(Class<?> c) {
        return legacybridge.facade.Overrides.has(c, legacybridge.v1122.net.minecraft.block.Block.class, "getLightValue");
    }

    LegacyBridgeBlock(Properties properties, legacybridge.v1122.net.minecraft.block.Block legacy) {
        super(properties);
        this.meta = (IntegerProperty) stateDefinition.getProperty("meta");
        this.legacy = legacy;
        this.ownLight = NEXT_ENTITY.get() && declaresLight(legacy.getClass());
        BlockState def = stateDefinition.any().setValue(meta, 0);
        if (def.hasProperty(OCCLUDES)) def = def.setValue(OCCLUDES, true);
        registerDefaultState(def);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NEXT_META.get());
        if (Boolean.TRUE.equals(NEXT_ENTITY.get())) builder.add(OCCLUDES);
    }

    /** A 1.12.2 bed as a spawn point: beside it, while it stands. */
    @Override
    public java.util.Optional<net.minecraft.server.level.ServerPlayer.RespawnPosAngle> getRespawnPosition(BlockState state, net.minecraft.world.entity.EntityType<?> type, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, float orientation) {
        if (!(legacy instanceof legacybridge.v1122.net.minecraft.block.BlockBed)) return super.getRespawnPosition(state, type, level, pos, orientation);
        return LegacySleep.standUp(type, level, pos, orientation).map(v -> net.minecraft.server.level.ServerPlayer.RespawnPosAngle.of(v, pos, 0F));
    }

    public IntegerProperty meta() { return meta; }
    public int maxMeta() { return meta.getPossibleValues().size() - 1; }
    public legacybridge.v1122.net.minecraft.block.Block legacy() { return legacy; }

    // ---- shapes: 1.12.2 asked the block per position for its outline box and its collision boxes

    private static final java.util.Map<java.util.List<legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB>, net.minecraft.world.phys.shapes.VoxelShape> SHAPES = new java.util.concurrent.ConcurrentHashMap<>();

    /** Block-local 1.12.2 boxes as one modern shape (cached: mods have few distinct ones). */
    private static net.minecraft.world.phys.shapes.VoxelShape shape(java.util.List<legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB> boxes) {
        return SHAPES.computeIfAbsent(boxes, list -> {
            var out = net.minecraft.world.phys.shapes.Shapes.empty();
            for (var b : list)
                if (b.field_72336_d > b.field_72340_a && b.field_72337_e > b.field_72338_b && b.field_72334_f > b.field_72339_c) // a flat box has no volume
                    out = net.minecraft.world.phys.shapes.Shapes.or(out, net.minecraft.world.phys.shapes.Shapes.box(b.field_72340_a, b.field_72338_b, b.field_72339_c, b.field_72336_d, b.field_72337_e, b.field_72334_f));
            return out.optimize();
        });
    }

    /** 1.12.2 isLadder: Tinkers' slime vines are climbed. */
    @Override public boolean isLadder(BlockState state, net.minecraft.world.level.LevelReader getter, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.LivingEntity entity) {
        return getter instanceof net.minecraft.world.level.Level level && legacy.isLadder(legacyState(state), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()),
                entity instanceof net.minecraft.world.entity.player.Player p && LegacyMenus.player(p) instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l ? l : null)
                || super.isLadder(state, getter, pos, entity);
    }

    /** The outline: the legacy getBoundingBox. Without a world (the game's per-state caches) it is the full block. */
    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter getter, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        if (isFluid()) return net.minecraft.world.phys.shapes.Shapes.empty(); // like vanilla's liquids: clicks pass through, blocks place into it
        if (!(getter instanceof net.minecraft.world.level.Level level)) return super.getShape(state, getter, pos, context);
        try {
            var box = legacy.func_185496_a(legacyState(state), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
            if (box != null && ownRayTest() && box.equals(FULL)) { // it finds its parts itself and says "whole block" here (Forge Multipart): look past the empty rest of it
                var parts = getCollisionShape(state, getter, pos, context);
                if (!parts.isEmpty()) return parts;
            }
            return box == null ? super.getShape(state, getter, pos, context) : shape(java.util.List.of(box));
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy bounding box of {} at {} failed", legacy, pos, e);
            return super.getShape(state, getter, pos, context);
        }
    }

    private static final legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB FULL = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0, 0, 0, 1, 1, 1);
    /** The mod's block has its own collisionRayTrace. */
    boolean ownRayTest() { return legacybridge.facade.Overrides.has(legacy.getClass(), legacybridge.v1122.net.minecraft.block.Block.class, "func_180636_a"); }

    /** Collision: the legacy addCollisionBoxToList, asked with the whole block as the colliding box. */
    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter getter, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        if (!hasCollision) return net.minecraft.world.phys.shapes.Shapes.empty();
        if (!(getter instanceof net.minecraft.world.level.Level level)) {
            // the game's per-state cache, which decides isSolid: 1.12.2 took solidity from the state's material (IC2's crop in its
            // shared tile-entity block is a plant: farmland under it must stay farmland)
            try { if (!legacy.func_149688_o(legacyState(state)).func_76220_a()) return net.minecraft.world.phys.shapes.Shapes.empty(); }
            catch (RuntimeException ignored) {}
            return super.getCollisionShape(state, getter, pos, context);
        }
        try {
            var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
            var found = new java.util.ArrayList<legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB>();
            legacy.func_185477_a(legacyState(state), LegacyWorlds.get(level), lpos, new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(lpos).func_186662_g(1), found, null, false);
            found.replaceAll(b -> b.func_72317_d(-pos.getX(), -pos.getY(), -pos.getZ()));
            return shape(found);
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy collision boxes of {} at {} failed", legacy, pos, e);
            return super.getCollisionShape(state, getter, pos, context);
        }
    }

    // ---- legacy behaviour (Survival): random ticks and drops

    @Override
    protected boolean isRandomlyTicking(BlockState state) { return legacy.func_149653_t(); }

    /**
     * A neighbour changed: the legacy neighborChanged (IC2 machines read redstone there).
     * shortcut: the modern game no longer says where the change was, so the legacy "from" position is this block's own; give the real one if a mod depends on it.
     */
    @Override
    protected void neighborChanged(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, Block neighbour, net.minecraft.world.level.redstone.Orientation orientation, boolean moved) {
        super.neighborChanged(state, level, pos, neighbour, orientation, moved);
        try {
            var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
            legacy.func_189540_a(legacyState(state), LegacyWorlds.get(level), lpos, NeoForgeWorldAccess.legacyBlock(neighbour), lpos);
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy neighborChanged of {} at {} failed", legacy, pos, e);
        }
    }

    // ---- redstone output: 1.12.2 canProvidePower / getWeakPower / getStrongPower (BuildCraft's gates, IC2's emitters); same side convention

    @Override
    protected boolean isSignalSource(BlockState state) {
        try { return legacy.func_149744_f(legacyState(state)); } catch (RuntimeException e) { return false; }
    }

    /** Comparators read a mod's block as 1.12.2: hasComparatorInputOverride, getComparatorInputOverride. */
    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        try { return legacy.func_149740_M(legacyState(state)); } catch (RuntimeException e) { return false; }
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side) {
        try { return legacy.func_180641_l(legacyState(state), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ())); }
        catch (RuntimeException e) { return 0; }
    }

    @Override
    protected int getSignal(BlockState state, net.minecraft.world.level.BlockGetter getter, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side) {
        return power(state, getter, pos, side, false);
    }

    @Override
    protected int getDirectSignal(BlockState state, net.minecraft.world.level.BlockGetter getter, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side) {
        return power(state, getter, pos, side, true);
    }

    private int power(BlockState state, net.minecraft.world.level.BlockGetter getter, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side, boolean strong) {
        if (!(getter instanceof net.minecraft.world.level.Level level)) return 0;
        try {
            var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
            var face = legacybridge.v1122.net.minecraft.util.EnumFacing.field_82609_l[side.get3DDataValue()];
            return strong ? legacy.func_176211_b(legacyState(state), LegacyWorlds.get(level), lpos, face) : legacy.func_180656_a(legacyState(state), LegacyWorlds.get(level), lpos, face);
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy redstone power of {} at {} failed", legacy, pos, e);
            return 0;
        }
    }

    /**
     * 1.12.2 breakBlock: Thaumcraft's taint features let a crawler out.
     * Plain blocks only: a tile entity block gets breakBlock from LegacyBridgeBlockEntity.preRemoveSideEffects, while its tile entity is still there
     * (contents that a mod drops in breakBlock, e.g. Thaumcraft's, drop once; smoke section drops checks that nothing drops twice).
     */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        if (this instanceof net.minecraft.world.level.block.EntityBlock) return;
        try {
            legacy.func_180663_b(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state));
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy breakBlock of {} at {} failed", legacy, pos, e);
        }
    }

    /** A scheduled tick (1.12.2 scheduleUpdate) runs the legacy updateTick. */
    @Override
    protected void tick(BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        try {
            legacy.func_180650_b(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state), new java.util.Random(random.nextLong()));
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy update tick of {} at {} failed", legacy, pos, e);
        }
    }

    /** 1.12.2 onEntityCollidedWithBlock, both sides (the Aether's portal block counts a player's time in it). */
    /** 1.12.2 onEntityWalk (the Aether's dungeon traps). */
    @Override
    public void stepOn(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState state, net.minecraft.world.entity.Entity entity) {
        var le = LegacyBridgeEntity.legacyOf(entity);
        if (le == null) return;
        try { legacy.func_176199_a(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), le); }
        catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.debug("legacy onEntityWalk of {} at {} failed", legacy, pos, e); }
    }

    @Override
    protected void entityInside(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effects, boolean precise) {
        boolean bridged = entity instanceof LegacyBridgeEntity || entity instanceof net.minecraft.world.entity.player.Player;
        // the game's own creatures and items only for a block that does something with them: each needs a stand-in
        var le = bridged ? LegacyBridgeEntity.legacyOf(entity) : !level.isClientSide() && declares("func_180634_a") ? LegacyDamage.legacy(entity) : null;
        if (le == null) return;
        var motion = entity.getDeltaMovement();
        float fall = (float) entity.fallDistance;
        var player = entity instanceof net.minecraft.world.entity.player.Player p && le instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer ? p : null;
        try {
            if (player != null) LegacyPlayerTick.in(player, (legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) le, motion, fall);
            legacy.func_180634_a(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state), le);
            // what it wrote (a blue aercloud's push, a cold one's soft landing) goes back to the real entity
            if (player != null) LegacyPlayerTick.out(player, (legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) le, motion, fall, level.isClientSide());
            else if (entity instanceof net.minecraft.world.entity.item.ItemEntity) {
                if (le instanceof LegacyItemEntityView v) v.pushed();
                if (le.field_70143_R != fall) entity.fallDistance = le.field_70143_R;
            } else if (!bridged) LegacyMobView.commit(entity);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.debug("legacy onEntityCollidedWithBlock of {} at {} failed", legacy, pos, e);
        }
    }

    /** 1.12.2 randomDisplayTick (client): flames, smoke, drips. */
    @Override
    public void animateTick(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        try { legacy.func_180655_c(legacyState(state), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), new java.util.Random(random.nextLong())); }
        catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.debug("legacy randomDisplayTick of {} at {} failed", legacy, pos, e); }
    }

    /** 1.12.2 eventReceived (addBlockEvent), both sides; a container passes it to its tile entity. */
    @Override
    protected boolean triggerEvent(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int id, int param) {
        if (legacy.func_189539_a(legacyState(state), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), id, param)) return true;
        // a block with a tile entity but no eventReceived of its own (ProjectE's chests) sent these for nothing in 1.12.2: others never saw the lid move
        return level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be && !legacybridge.facade.Overrides.has(legacy.getClass(), legacybridge.v1122.net.minecraft.block.Block.class, "func_189539_a") && be.triggerEvent(id, param);
    }

    @Override
    public int getFlammability(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side) { return burns(level, pos, side, legacy::getFlammability); }
    @Override
    public int getFireSpreadSpeed(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side) { return burns(level, pos, side, legacy::getFireSpreadSpeed); }
    private interface Burns { int ask(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side); }
    private int burns(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side, Burns asked) {
        if (!(level instanceof net.minecraft.world.level.Level l)) return 0;
        try { return asked.ask(LegacyWorlds.get(l), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), side == null ? legacybridge.v1122.net.minecraft.util.EnumFacing.UP : legacybridge.v1122.net.minecraft.util.EnumFacing.func_82600_a(side.get3DDataValue())); }
        catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.debug("legacy fire values of {} at {} failed", legacy, pos, e); return 0; }
    }

    /** 1.12.2 randomTick: saplings grow, rubber wood regrows resin. */
    @Override
    protected void randomTick(BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        try {
            legacy.func_180645_a(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state), new java.util.Random(random.nextLong()));
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy random tick of {} at {} failed", legacy, pos, e);
        }
    }

    // ---- 1.12.2 fluid blocks (Forge BlockFluidBase): modern fluid state, so the game draws, slows and floats like a fluid; the legacy block's own updateTick still does the flowing

    private Boolean fluid;

    private boolean isFluid() {
        if (fluid == null) fluid = legacy instanceof legacybridge.v1122.net.minecraftforge.fluids.IFluidBlock fb && fb.getFluid() != null;
        return fluid;
    }

    /** Level 0 is a source; level n (1..7) is a flowing fluid n/8 less full (Forge: quantaPerBlock - level). shortcut: BlockFluidFinite's meta means something else, treated the same. */
    @Override
    protected net.minecraft.world.level.material.FluidState getFluidState(BlockState state) {
        if (!isFluid()) return super.getFluidState(state);
        var f = LegacyFluids.modern(((legacybridge.v1122.net.minecraftforge.fluids.IFluidBlock) legacy).getFluid());
        if (!(f instanceof net.minecraft.world.level.material.FlowingFluid ff)) return super.getFluidState(state);
        int level = state.getValue(meta);
        return level == 0 ? ff.getSource(false) : ff.getFlowing(Math.max(1, 8 - level), false);
    }

    /** 1.12.2 onBlockAdded: the block is new here (icestone freezes what is around it; Forge's fluids schedule their first flow). */
    @Override
    protected void onPlace(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (!old.is(this) && !level.isClientSide())
            try { legacy.func_176213_c(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state)); }
            catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.debug("legacy onBlockAdded of {} at {} failed", legacy, pos, e); }
    }

    /** No item names a placed fluid block (Jade, the death screen): the fluid's own English name, not the raw key. */
    @Override
    public net.minecraft.network.chat.MutableComponent getName() {
        if (isFluid()) {
            var name = ((legacybridge.v1122.net.minecraftforge.fluids.IFluidBlock) legacy).getFluid().getLocalizedName(null);
            if (name != null && !name.isBlank()) return net.minecraft.network.chat.Component.literal(name);
        }
        return super.getName();
    }

    /** 1.12.2 ENTITYBLOCK_ANIMATED: the tile-entity renderer draws the whole block (BuildCraft engines), so no block model under it. */
    @Override
    protected net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        if (isFluid()) return net.minecraft.world.level.block.RenderShape.INVISIBLE; // the fluid renderer draws it from getFluidState
        try {
            // legacy INVISIBLE (BlockContainer default) draws no block model in 1.12.2, only the tile-entity renderer (Thaumcraft's bellows and hungry chest:
            // their blockstate model is for the item); a block with INVISIBLE and no renderer still draws its model
            var type = legacy.func_149645_b(legacyState(state));
            if (type == legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.ENTITYBLOCK_ANIMATED
                    || type == legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.INVISIBLE && drawnOnlyByTesr())
                return net.minecraft.world.level.block.RenderShape.INVISIBLE;
        } catch (RuntimeException e) { /* fall back to the model */ }
        return super.getRenderShape(state);
    }

    private Boolean onlyTesr;

    /** Client: this block's tile entity has a renderer (1.12.2 drew nothing else for an INVISIBLE block). Worked out once. */
    private boolean drawnOnlyByTesr() {
        if (onlyTesr == null) {
            boolean r = false;
            // any variant: Portal Gun's master cell has the renderer, its other cell a plain tile entity, and neither has a model
            for (int m = 0; m < 16 && !r; m++) {
                try {
                    var st = legacy.func_176203_a(m);
                    var te = legacy.hasTileEntity(st) ? legacy.createTileEntity(null, st) : null;
                    r = te != null && legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.field_147556_a.func_147547_b(te) != null;
                } catch (RuntimeException e) { /* keep the model */ }
            }
            onlyTesr = r;
        }
        return onlyTesr;
    }

    /** The legacy state for this block state (its metadata). */
    legacybridge.v1122.net.minecraft.block.state.IBlockState legacyState(BlockState state) {
        try { return legacy.func_176203_a(state.getValue(meta)); } catch (RuntimeException e) { return legacy.func_176223_P(); }
    }

    /** Pick block (creative middle-click, Jade's name): the legacy block's own getPickBlock, so IC2 ores (one block, metas) give their variant, not meta 0. */
    @Override
    protected net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader reader, net.minecraft.core.BlockPos pos, BlockState state, boolean includeData) {
        if (reader instanceof net.minecraft.world.level.Level level) {
            try {
                var picked = LegacyStacks.toModern(legacy.getPickBlock(legacyState(state), null, LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), null));
                if (!picked.isEmpty()) return picked;
            } catch (RuntimeException e) { LegacyBridgeMod.LOG.debug("legacy getPickBlock of {} failed", legacy, e); }
        }
        // IC2 machines need their tile entity for getPickBlock (it reads the TE at the block, not the state); a state
        // with no tile entity yet (creative pick-block, Jade) must still give its variant, not meta 0.
        return LegacyContent.stack(this.asItem(), state.getValue(meta));
    }

    /** 1.12 harvest rule (setHarvestLevel tool + level): a player digging with a tool that can't harvest this state gets no drops. */
    boolean toolCannotHarvest(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        var tool = params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL);
        if (tool == null || !(params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY) instanceof net.minecraft.world.entity.player.Player)) return false;
        if (!(tool instanceof net.minecraft.world.item.ItemStack stack)) return false; // shortcut: a non-stack tool drops as before
        try {
            var held = LegacyStacks.toLegacy(stack);
            return held != null && !legacy.legacyBridgeCanHarvest(legacyState(state), held);
        } catch (RuntimeException e) { return false; }
    }

    /** 1.12.2's IGrowable (the Aether's saplings): bone meal asks the legacy block. */
    @Override
    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, BlockState state, net.minecraft.world.level.block.BonemealSource source) {
        return legacy instanceof legacybridge.v1122.net.minecraft.block.IGrowable g && level instanceof net.minecraft.world.level.Level l
                && g.func_176473_a(LegacyWorlds.get(l), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state), l.isClientSide());
    }

    @Override
    public boolean isBonemealSuccess(net.minecraft.world.level.Level level, net.minecraft.util.RandomSource random, net.minecraft.core.BlockPos pos, BlockState state, net.minecraft.world.level.block.BonemealSource source) {
        return legacy instanceof legacybridge.v1122.net.minecraft.block.IGrowable g
                && g.func_180670_a(LegacyWorlds.get(level), new java.util.Random(random.nextLong()), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state));
    }

    @Override
    public void performBonemeal(net.minecraft.server.level.ServerLevel level, net.minecraft.util.RandomSource random, net.minecraft.core.BlockPos pos, BlockState state, net.minecraft.world.level.block.BonemealSource source) {
        if (legacy instanceof legacybridge.v1122.net.minecraft.block.IGrowable g)
            g.func_176474_b(LegacyWorlds.get(level), new java.util.Random(random.nextLong()), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state));
    }

    /** 1.12.2's onBlockHarvested, before a player's break (a creative player takes a bed's other half with it). */
    @Override
    public BlockState playerWillDestroy(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState state, net.minecraft.world.entity.player.Player player) {
        if (!level.isClientSide() && !declares("removedByPlayer") /* that one tells onBlockHarvested itself */ && (declares("func_176208_a") || legacy instanceof legacybridge.v1122.net.minecraft.block.BlockBed)) try {
            legacy.func_176208_a(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state), LegacyMenus.player(player));
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy onBlockHarvested of {} failed", legacy.getRegistryName(), e);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** Forge's removedByPlayer, for a block with its own: it says what goes (Forge Multipart takes one part and leaves the rest of the space). */
    @Override
    public boolean onDestroyedByPlayer(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.item.ItemStack tool, boolean willHarvest, net.minecraft.world.level.material.FluidState fluid) {
        if (!declares("removedByPlayer")) return super.onDestroyedByPlayer(state, level, pos, player, tool, willHarvest, fluid);
        var lp = level.isClientSide() ? LegacyPlayerTick.Client.looking(player) : LegacyMenus.player(player);
        if (lp == null) return super.onDestroyedByPlayer(state, level, pos, player, tool, willHarvest, fluid);
        try {
            boolean removed = legacy.removedByPlayer(legacyState(state), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), lp, willHarvest);
            // one that stays for its harvestBlock (EnderStorage) goes now: its drops come the modern way (playerDestroy)
            if (removed && willHarvest && !level.isClientSide() && level.getBlockState(pos).is(this)) return super.onDestroyedByPlayer(state, level, pos, player, tool, willHarvest, fluid);
            return removed;
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy removedByPlayer of {} failed", legacy.getRegistryName(), e);
            return super.onDestroyedByPlayer(state, level, pos, player, tool, willHarvest, fluid);
        }
    }

    /** 1.12.2's harvestBlock, for a block with its own (the Aether's double drops and amber, berry bushes): it drops what it likes. */
    @Override
    public void playerDestroy(net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer player, net.minecraft.core.BlockPos pos, BlockState state, net.minecraft.world.level.block.entity.BlockEntity blockEntity, net.minecraft.world.item.ItemStack tool) {
        // shortcut: a block that keeps itself for its harvest (removedByPlayer: EnderStorage) still drops the modern way, the bridge has removed it by now
        if (!declares("func_180657_a") || declares("removedByPlayer")) { super.playerDestroy(level, player, pos, state, blockEntity, tool); return; }
        var lp = LegacyMenus.player(player);
        var before = LegacyMenus.syncInventory(player, lp);
        try {
            var held = LegacyStacks.toLegacy(tool);
            legacy.func_180657_a(LegacyWorlds.get(level), lp, new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state),
                    blockEntity instanceof LegacyBridgeBlockEntity be ? be.legacy() : null, held == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : held);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy harvestBlock of {} failed", legacy.getRegistryName(), e);
            super.playerDestroy(level, player, pos, state, blockEntity, tool);
            return; // with its experience
        } finally { LegacyMenus.close(lp, before); }
        int xp = net.minecraft.world.item.enchantment.EnchantmentHelper.processBlockExperience(level, tool, getExpDrop(state, level, pos, blockEntity, player, tool));
        if (xp > 0) popExperience(level, pos, xp);
    }

    /** getExpDrop: the experience in an ore (Aether, Thaumcraft). */
    @Override
    public int getExpDrop(BlockState state, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.entity.BlockEntity blockEntity, net.minecraft.world.entity.Entity breaker, net.minecraft.world.item.ItemStack tool) {
        if (!declares("getExpDrop") || !(level instanceof net.minecraft.server.level.ServerLevel sl)) return 0;
        try {
            int fortune = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(sl.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.FORTUNE), tool);
            return Math.max(0, legacy.getExpDrop(legacyState(state), LegacyWorlds.get(sl), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), fortune));
        } catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("legacy experience of {} failed", legacy.getRegistryName(), e); return 0; }
    }

    /** Whether the mod's own class (or one of its parents) has that method, not only the facade. */
    private boolean declares(String method) {
        return legacybridge.facade.Overrides.has(legacy.getClass(), null, method);
    }

    /** 1.12.2 slipperiness (quicksoil): the legacy block's, 0.6 being ordinary ground in both games. */
    @Override
    public float getFriction(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity) {
        return legacy.field_149765_K;
    }

    /** Drops are the legacy block's own (1.12.2 getDrops: leaves give saplings now and then); the loot table if that fails. */
    @Override
    protected java.util.List<net.minecraft.world.item.ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        if (toolCannotHarvest(state, params)) return java.util.List.of();
        var origin = params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN);
        if (origin == null || !(params.getLevel() instanceof net.minecraft.server.level.ServerLevel level)) return super.getDrops(state, params);
        var pos = net.minecraft.core.BlockPos.containing(origin);
        try {
            java.util.List<net.minecraft.world.item.ItemStack> out = new java.util.ArrayList<>();
            for (Object o : legacy.getDrops(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacyState(state), 0)) {
                var m = LegacyStacks.toModern((legacybridge.v1122.net.minecraft.item.ItemStack) o);
                if (!m.isEmpty()) out.add(m);
            }
            return out;
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy drops of {} failed; using the loot table", legacy, e);
            return super.getDrops(state, params);
        }
    }

    /** The generated loot table's drops (the variant's own item). */
    java.util.List<net.minecraft.world.item.ItemStack> lootTableDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        return super.getDrops(state, params);
    }

    /**
     * Mining time from the legacy block's hardness for this state (IC2's ores set it per state, not in the
     * block's hardness field), with the modern formula (speed / hardness / 30, any tool drops it).
     * shortcut: asked without a world, as the client must agree with the server; blocks whose hardness needs
     * their tile entity fall back to the registered hardness.
     */
    @Override
    protected float getDestroyProgress(BlockState state, net.minecraft.world.entity.player.Player player, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        float hardness;
        try {
            hardness = legacy.func_176195_g(legacyState(state), null, null);
        } catch (RuntimeException e) {
            return super.getDestroyProgress(state, player, level, pos);
        }
        if (hardness < 0) return 0;
        if (hardness == 0) return 1;
        var held = LegacyStacks.toLegacy(player.getMainHandItem());
        boolean harvest = held == null || legacy.legacyBridgeCanHarvest(legacyState(state), held); // 1.12: 100 instead of 30 when the tool can't harvest
        return player.getDestroySpeed(state) / hardness / (harvest ? 30F : 100F);
    }

    /** Does the legacy block do anything on right-click (a window, ProjectE's transmutation table)? Only then is the click taken, so blocks that don't stay placeable-against. */
    final boolean activates() {
        return legacybridge.facade.Overrides.has(legacy.getClass(), legacybridge.v1122.net.minecraft.block.Block.class, "func_180639_a");
    }

    /** Right-click: the legacy block's own onBlockActivated (tile entity blocks: LegacyBridgeEntityBlock). */
    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
        if (!activates()) return net.minecraft.world.InteractionResult.PASS;
        if (!(player instanceof net.minecraft.server.level.ServerPlayer sp)) {
            // 1.12.2 ran onBlockActivated on the client too: a block may open its screen only there (the Aether's Sun Altar, Wireless Redstone's transmitter)
            if (level.isClientSide()) LegacyPlayerTick.Client.activate(player, this, state, pos, hit);
            return net.minecraft.world.InteractionResult.SUCCESS; // the server decides
        }
        return LegacyMenus.open(sp, pos, hit.getDirection(), hit.getLocation()) ? net.minecraft.world.InteractionResult.SUCCESS_SERVER : net.minecraft.world.InteractionResult.PASS;
    }
}
