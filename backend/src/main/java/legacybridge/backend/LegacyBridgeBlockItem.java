package legacybridge.backend;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Item form of a bridged legacy block: places the variant (legacy metadata) the stack carries. */
public class LegacyBridgeBlockItem extends BlockItem {
    private final legacybridge.v1122.net.minecraft.item.Item legacy;
    private final String namespace, path;

    public LegacyBridgeBlockItem(Block block, Properties properties, legacybridge.v1122.net.minecraft.item.Item legacy, String namespace, String path) {
        super(block, properties);
        this.legacy = legacy;
        this.namespace = namespace;
        this.path = path;
    }

    public legacybridge.v1122.net.minecraft.item.Item legacy() { return legacy; }

    /** How many of it go in one slot: the legacy item's own limit (tools and batteries: 1). */
    @Override
    public int getMaxStackSize(net.minecraft.world.item.ItemStack stack) { return LegacyStacks.limit(stack, legacy); }

    @Override
    protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
        BlockState s = super.getPlacementState(context);
        int meta = LegacyContent.metaOf(context.getItemInHand());
        if (s == null || !(s.getBlock() instanceof LegacyBridgeBlock b) || meta > b.maxMeta()) return s;
        return s.setValue(b.meta(), placedMeta(context, b, meta));
    }

    /** 1.12.2 ItemBlock asked the block for its state (which way stairs face, a slab's half), with the click to go by. */
    private static int placedMeta(BlockPlaceContext context, LegacyBridgeBlock b, int meta) {
        var p = context.getClickedPos();
        if (!(context.getLevel() instanceof net.minecraft.server.level.ServerLevel level) || context.getPlayer() == null || !ownState(b.legacy())) return meta;
        try {
            var clicked = context.replacingClickedOnBlock() ? p : p.relative(context.getClickedFace().getOpposite());
            var hit = context.getClickLocation();
            var state = b.legacy().func_180642_a(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()),
                    legacybridge.v1122.net.minecraft.util.EnumFacing.field_82609_l[context.getClickedFace().get3DDataValue()],
                    (float) (hit.x - clicked.getX()), (float) (hit.y - clicked.getY()), (float) (hit.z - clicked.getZ()), meta, LegacyMenus.player(context.getPlayer()));
            int made = b.legacy().func_176201_c(state);
            return made >= 0 && made <= b.maxMeta() ? made : meta;
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.debug("legacy getStateForPlacement of {} failed", b.legacy(), e);
            return meta;
        }
    }

    private static boolean ownState(legacybridge.v1122.net.minecraft.block.Block b) {
        return legacybridge.facade.Overrides.has(b.getClass(), legacybridge.v1122.net.minecraft.block.Block.class, "func_180642_a");
    }

    /** A slab's own item (ItemSlab, the Aether's) joins two halves in onItemUse, which the game's placing knows nothing of. */
    @Override
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext ctx) {
        if (getBlock() instanceof LegacyBridgeBlock b && b.legacy() instanceof legacybridge.v1122.net.minecraft.block.BlockSlab && legacybridge.facade.Overrides.has(legacy.getClass(), null, "func_180614_a"))
            return LegacyMachines.useOn(ctx, legacy);
        return super.useOn(ctx);
    }

    /** 1.12.2 ItemBlock asked canPlaceBlockOnSide (torch-like blocks need a support): ask the legacy block when it has its own rule. */
    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        if (!super.canPlace(context, state)) return false;
        if (!(getBlock() instanceof LegacyBridgeBlock lb) || !ownPlacementRule(lb.legacy())) return true;
        var p = context.getClickedPos();
        try {
            return lb.legacy().func_176198_a(LegacyWorlds.get(context.getLevel()), new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()),
                    legacybridge.v1122.net.minecraft.util.EnumFacing.field_82609_l[context.getClickedFace().get3DDataValue()]);
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy canPlaceBlockOnSide of {} failed", lb.legacy(), e);
            return true;
        }
    }

    /** Does the legacy block (or a mod superclass) override canPlaceBlockOnSide / canPlaceBlockAt? Only then is it asked; the facade default is the replaceable check the game already did. */
    static boolean overridesPlacement(legacybridge.v1122.net.minecraft.block.Block b) {
        return legacybridge.facade.Overrides.has(b.getClass(), legacybridge.v1122.net.minecraft.block.Block.class, "func_176198_a", "func_176196_c");
    }

    private Boolean ownRule;
    private boolean ownPlacementRule(legacybridge.v1122.net.minecraft.block.Block b) {
        if (ownRule == null) ownRule = overridesPlacement(b);
        return ownRule;
    }

    /** After the modern placement, a tile-entity block's legacy item places it its own way (IC2 creates the machine there). */
    @Override
    public net.minecraft.world.InteractionResult place(BlockPlaceContext context) {
        ItemStack held = context.getItemInHand().copyWithCount(1); // now: in Survival placing uses the stack up (the last one becomes empty)
        var result = super.place(context);
        if (result.consumesAction() && context.getLevel() instanceof net.minecraft.server.level.ServerLevel level
                && getBlock() instanceof LegacyBridgeEntityBlock && legacy instanceof legacybridge.v1122.net.minecraft.item.ItemBlock ib) {
            var stack = LegacyStacks.toLegacy(held); // with its NBT: IC2 keeps a wrenched storage block's energy there
            if (!LegacyMachines.placeLegacy(level, context.getClickedPos(), context.getClickedFace(), ib, stack, context.getPlayer())) {
                level.removeBlock(context.getClickedPos(), false); // the mod refused (e.g. a reactor chamber away from a reactor): no empty shell
                var p = context.getPlayer();
                if (p != null && !p.isCreative()) p.getInventory().placeItemBackInInventory(held, net.minecraft.util.Prediction.SERVER_ONLY);
                return net.minecraft.world.InteractionResult.FAIL;
            }
        }
        return result;
    }

    @Override public boolean isBarVisible(ItemStack stack) { return LegacyMachines.bar(stack, legacy) != null; }
    @Override public int getBarWidth(ItemStack stack) { double[] b = LegacyMachines.bar(stack, legacy); return b == null ? 0 : (int) Math.round(13.0D * (1.0D - b[0])); }
    @Override public int getBarColor(ItemStack stack) { double[] b = LegacyMachines.bar(stack, legacy); return b == null ? 0 : (int) b[1]; }

    @Override public boolean canEquip(ItemStack stack, net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.world.entity.LivingEntity entity) {
        var own = LegacyItemHooks.validArmor(legacy, stack, slot, entity);
        return own != null ? own : super.canEquip(stack, slot, entity);
    }

    @Override public boolean onEntityItemUpdate(ItemStack stack, net.minecraft.world.entity.item.ItemEntity entity) { return LegacyItemHooks.droppedTick(legacy, entity); }

    /** The legacy item's addInformation lines (IC2's charge and tier, GraviSuite's mode, Tinkers' tool stats). */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> out, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        LegacyTooltips.append(legacy, stack, out, flag);
    }

    @Override
    public Component getName(ItemStack stack) {
        String key = LegacyContent.keyOf(stack);
        if (key != null) return Component.literal(LegacyNames.readable(LegacyContent.nameOfKey(key, path))); // an NBT variant (tin cable)
        return LegacyContent.coloured(LegacyNames.readable(LegacyContent.name(legacy, namespace, path, LegacyContent.metaOf(stack))), legacy, stack);
    }
}
